package com.ruoyi.system.dict.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.mapper.DictTypeMapper;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.ruoyi.framework.tenant.core.util.TenantUtils.GLOBAL_TENANT_ID;

/**
 * 启动时将已装配模块的枚举写入平台基线，供 SQL 查询。业务读取仍使用枚举和当前租户差异。
 * 编码冲突或未声明的退役项阻止启动，避免覆盖动态类型或静默丢失历史语义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DictBaselineInitializer implements ApplicationRunner {

    /** 已校验的标准字典目录。 */
    private final DictCatalog catalog;
    /** 平台字典类型与动态模板使用同一张表。 */
    private final DictTypeMapper types;
    /** 按类型和编码定位平台标准项。 */
    private final DictDataMapper items;

    /**
     * 在同一事务内同步类型和选项，完成后恢复调用线程的租户上下文。
     *
     * @param args 应用启动参数
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        TenantUtils.execute(GLOBAL_TENANT_ID, this::synchronize);
    }

    /** 先锁定平台基线，串行处理同一数据库上的多实例启动。 */
    private void synchronize() {
        List<DictTypeDO> existing = types.selectListForUpdate(new LambdaQueryWrapper<DictTypeDO>()
                .eq(DictTypeDO::getTenantId, GLOBAL_TENANT_ID).orderByAsc(DictTypeDO::getDictTypeId));
        for (DictTypeDO row : existing) {
            if (!catalog.category(row.getType()).name().equals(row.getCategory())) {
                throw new IllegalStateException("平台字典分类与枚举冲突，请先核实迁移或模块配置：" + row.getType());
            }
        }
        if (catalog.codes().isEmpty()) {
            return;
        }
        checkTypeConflicts();
        syncTypes(existing);
        // 首次建基线前由升级脚本核对旧库。此后才有上一次发布的标准定义可供比较。
        syncItems(existing.stream().anyMatch(row -> catalog.codes().contains(row.getType())));
    }

    /** 以本次发布的枚举为准，跨租户仅返回冲突记录的定位编号，停用类型仍占用名称。 */
    private void checkTypeConflicts() {
        List<String> names = catalog.codes().stream().map(code -> catalog.type(code).getName())
                .collect(Collectors.toList());
        List<String> conflicts = TenantUtils.executeIgnore(() ->
                types.findStandardConflicts(catalog.codes(), names, DictTypeMapper.NAME_WHITESPACE));
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("字典类型编码或名称与标准定义冲突，请核实租户编号/类型编号（最多 20 条）："
                    + String.join(", ", conflicts));
        }
    }

    /** 新增缺少的类型，已有记录保留主键及创建信息。 */
    private void syncTypes(List<DictTypeDO> existing) {
        Map<String, DictTypeDO> byCode = existing.stream()
                .collect(Collectors.toMap(DictTypeDO::getType, Function.identity()));
        List<DictTypeDO> missing = new ArrayList<>();
        for (String code : catalog.codes()) {
            DictTypeDO expected = catalog.type(code);
            DictTypeDO current = byCode.get(code);
            if (current == null) {
                expected.setTenantId(GLOBAL_TENANT_ID);
                missing.add(expected);
            } else if (!expected.getName().equals(current.getName()) || !expected.getStatus().equals(current.getStatus())) {
                types.updateById(expected.setDictTypeId(current.getDictTypeId()));
            }
        }
        if (!missing.isEmpty()) {
            types.insertBatch(missing);
        }
    }

    /** 只写有变化的标准项。删除枚举值前应将其列入 history。 */
    private void syncItems(boolean hasBaseline) {
        Map<String, Map<String, DictDataDO>> existing = new HashMap<>();
        for (DictDataDO row : items.selectList(new LambdaQueryWrapper<DictDataDO>()
                .eq(DictDataDO::getTenantId, GLOBAL_TENANT_ID).in(DictDataDO::getDictType, catalog.codes()))) {
            if (!catalog.isStandardItem(row.getDictType(), row.getValue())) {
                throw new IllegalStateException("平台字典项缺少枚举或历史声明：" + row.getDictType() + "/" + row.getValue());
            }
            existing.computeIfAbsent(row.getDictType(), type -> new HashMap<>()).put(row.getValue(), row);
        }
        List<DictDataDO> missing = new ArrayList<>();
        List<DictDataDO> changes = new ArrayList<>();
        List<DictDataDO> newlySelectable = new ArrayList<>();
        for (DictDataDO expected : catalog.merge(null, Collections.emptyList())) {
            DictDataDO current = existing.getOrDefault(expected.getDictType(), Collections.emptyMap())
                    .get(expected.getValue());
            if (hasBaseline && CommonStatusEnum.isEnable(expected.getStatus())
                    && (current == null || !CommonStatusEnum.isEnable(current.getStatus()))) {
                newlySelectable.add(expected);
            }
            if (current == null) {
                expected.setTenantId(GLOBAL_TENANT_ID);
                missing.add(expected);
            } else if (!sameDisplay(current, expected)) {
                changes.add(expected.setDictDataId(current.getDictDataId()).setRemark(current.getRemark()));
            }
        }
        checkNewCodes(newlySelectable);
        if (!missing.isEmpty()) {
            items.insertBatch(missing);
        }
        if (!changes.isEmpty()) {
            items.updateBatch(changes);
        }
        log.info("平台标准字典共 {} 类，新增 {} 项，更新 {} 项", catalog.codes().size(), missing.size(), changes.size());
    }

    /** 新增和重新启用的编码一起核对，防止复用租户存量数据的历史语义。 */
    private void checkNewCodes(List<DictDataDO> additions) {
        if (additions.isEmpty()) {
            return;
        }
        String occupied = TenantUtils.executeIgnore(() -> items.findOccupiedStandardCode(additions));
        if (occupied != null) {
            throw new IllegalStateException("新增或重新启用的标准项与租户历史编码冲突，请核实语义并迁移：" + occupied);
        }
    }

    /** 无变化时不执行更新，保留平台记录的更新时间。 */
    private static boolean sameDisplay(DictDataDO current, DictDataDO expected) {
        return Objects.equals(current.getLabel(), expected.getLabel())
                && Objects.equals(current.getStatus(), expected.getStatus())
                && Objects.equals(current.getSort(), expected.getSort())
                && Objects.equals(current.getColorType(), expected.getColorType())
                && Objects.equals(current.getCssClass(), expected.getCssClass());
    }

}
