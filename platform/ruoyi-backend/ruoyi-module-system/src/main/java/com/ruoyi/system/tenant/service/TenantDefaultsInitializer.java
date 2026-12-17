package com.ruoyi.system.tenant.service;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.mapper.DictTypeMapper;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.notify.mapper.NotifyTemplateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 创建租户时在开户事务中复制平台动态字典和站内信模板，之后各租户独立维护。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class TenantDefaultsInitializer {

    /**
     * 字典类型，先于字典值复制。
     *
     * @since 1.0.0
     */
    private final DictTypeMapper dictTypes;
    /** 标准类型由枚举提供，不继承平台租户的展示差异。 */
    private final DictCatalog catalog;
    /**
     * 字典值通过类型编码关联。
     *
     * @since 1.0.0
     */
    private final DictDataMapper dictData;
    /**
     * 站内信模板按编码引用。
     *
     * @since 1.0.0
     */
    private final NotifyTemplateMapper notifications;

    /**
     * 仅在新租户上下文中执行一次，复制失败时由开户事务统一回滚。
     *
     * @since 1.0.0
     */
    public void initialize() {
        copy(dictTypes, row -> catalog.category(row.getType()) == DictEnum.Category.DYNAMIC,
                row -> row.setDictTypeId(null));
        copy(dictData, row -> catalog.category(row.getDictType()) == DictEnum.Category.DYNAMIC,
                row -> row.setDictDataId(null));
        copy(notifications, row -> true, row -> row.setNotifyTemplateId(null));
    }

    /**
     * 只从保留的 0 号空间读取默认值。切回目标租户后重新生成主键和审计字段。
     *
     * @since 1.0.0
     */
    private <T extends TenantBaseDO> void copy(BaseMapperX<T> mapper, Predicate<T> include, Consumer<T> resetId) {
        Long target = TenantContextHolder.getRequiredTenantId();
        if (target <= 0 || TenantContextHolder.isIgnore()) {
            throw new IllegalStateException("初始化需要有效的新租户上下文");
        }
        List<T> defaults = TenantUtils.execute(TenantUtils.GLOBAL_TENANT_ID,
                () -> mapper.selectList("tenant_id", TenantUtils.GLOBAL_TENANT_ID));
        defaults.removeIf(include.negate());
        for (T row : defaults) {
            resetId.accept(row);
            row.clean();
            row.setTenantId(target);
        }
        if (!defaults.isEmpty()) {
            mapper.insertBatch(defaults);
        }
    }

}
