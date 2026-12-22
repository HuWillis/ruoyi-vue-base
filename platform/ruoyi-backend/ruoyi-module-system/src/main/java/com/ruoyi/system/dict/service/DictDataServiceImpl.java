package com.ruoyi.system.dict.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.annotations.VisibleForTesting;
import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.common.util.object.PageUtils;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.mybatis.core.util.JdbcUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 字典数据服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class DictDataServiceImpl implements DictDataService {

    /**
     * 排序 dictType > sort。
     *
     * @since 1.0.0
     */
    private static final Comparator<DictDataDO> COMPARATOR_TYPE_AND_SORT = Comparator
            .comparing(DictDataDO::getDictType)
            .thenComparingInt(DictDataDO::getSort);

    /**
     * 字典类型服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictTypeService dictTypeService;

    /**
     * 字典数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataMapper dictDataMapper;
    /** 模块已注册的标准定义。 */
    @Resource
    private DictCatalog catalog;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DictDataDO> getDictDataList(Integer status, String dictType) {
        String type = catalog.resolveType(StrUtil.blankToDefault(dictType, null));
        List<DictDataDO> list = catalog.merge(type, dictDataMapper.selectListByType(type));
        if (type == null) {
            Map<String, DictTypeDO> parents = new HashMap<>();
            dictTypeService.getDictTypeList().forEach(parent -> parents.put(parent.getType(), parent));
            for (DictDataDO row : list) {
                String stored = row.getDictType();
                // 旧库可能按不同大小写保存父子编码。只对未命中的旧编码按数据库排序规则补查一次。
                if (!parents.containsKey(stored)) {
                    parents.put(stored, dictTypeService.getDictType(stored));
                }
                applyParent(row, parents.get(stored));
            }
        } else if (catalog.category(type) == DictEnum.Category.DYNAMIC) {
            DictTypeDO parent = dictTypeService.getDictType(type);
            list.forEach(row -> applyParent(row, parent));
        }
        if (status != null) {
            list.removeIf(row -> !status.equals(row.getStatus()));
        }
        list.sort(COMPARATOR_TYPE_AND_SORT);
        return list;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<DictDataDO> getDictDataPage(DictDataPageReqVO pageReqVO) {
        String type = catalog.resolveType(StrUtil.blankToDefault(pageReqVO.getDictType(), null));
        if (StrUtil.isNotBlank(type) && catalog.category(type) == DictEnum.Category.DYNAMIC) {
            PageResult<DictDataDO> page = dictDataMapper.selectDynamicPage(pageReqVO, catalog.codes());
            if (page.getList().stream().anyMatch(row -> !type.equals(row.getDictType()))) {
                DictTypeDO parent = dictTypeService.getDictType(type);
                if (parent != null) {
                    page.getList().forEach(row -> row.setDictType(parent.getType()));
                }
            }
            return page;
        }
        List<DictDataDO> list = type == null
                ? catalog.merge(null, dictDataMapper.selectList(DictDataDO::getDictType, catalog.codes()))
                : getDictDataList(pageReqVO.getStatus(), type);
        if (type == null) {
            if (pageReqVO.getStatus() != null) {
                list.removeIf(row -> !pageReqVO.getStatus().equals(row.getStatus()));
            }
            list.sort(COMPARATOR_TYPE_AND_SORT);
        }
        if (StrUtil.isNotBlank(pageReqVO.getLabel())) {
            list.removeIf(row -> !StrUtil.containsIgnoreCase(row.getLabel(), pageReqVO.getLabel()));
        }
        if (type == null) {
            return DictCatalog.appendStandardPage(pageReqVO,
                    dictDataMapper.selectDynamicPage(pageReqVO, catalog.codes()), list);
        }
        return PageUtils.buildPageResult(pageReqVO, list);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictDataDO getDictData(Long id) {
        DictDataDO row = dictDataMapper.selectById(id);
        if (row == null) {
            return null;
        }
        if (catalog.category(row.getDictType()) != DictEnum.Category.DYNAMIC) {
            return getDictData(row.getDictType(), row.getValue());
        }
        DictTypeDO parent = dictTypeService.getDictType(row.getDictType());
        return parent == null ? row : row.setDictType(parent.getType());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    // 定位类型后可能等待其他新增事务，获锁后必须能读到刚提交的编码。
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public Long createDictData(DictDataSaveReqVO createReqVO) {
        // 同一租户、同一动态类型串行分配编码，历史项与有效项一起检查。
        catalog.requireDynamic(createReqVO.getDictType());
        validateLabel(createReqVO.getLabel());
        if (!StrUtil.equals(createReqVO.getValue(), StrUtil.trim(createReqVO.getValue()))) {
            throw invalidParamException("字典键值不能包含首尾空白");
        }
        if (StrUtil.contains(createReqVO.getValue(), ',')) {
            throw invalidParamException("字典键值不能包含英文逗号，请使用独立编码");
        }
        DictTypeDO definition = lockEnabledType(createReqVO.getDictType());
        // 校验字典数据的值的唯一性
        validateDictDataValueUnique(null, definition.getType(), createReqVO.getValue());

        // 插入动态字典项
        DictDataDO dictData = BeanUtils.toBean(createReqVO, DictDataDO.class);
        dictDataMapper.insert(dictData.setDictDataId(null).setDictType(definition.getType()));
        // 提交之前其他请求仍可能读到旧值，提交成功再清除索引。
        invalidateAfterCommit(definition.getType());
        return dictData.getDictDataId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void updateDictData(DictDataSaveReqVO updateReqVO) {
        validateLabel(updateReqVO.getLabel());
        // 校验自己存在
        DictDataDO current = validateDictDataExists(updateReqVO.getId());
        if (!current.getValue().equals(updateReqVO.getValue())) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        // 与新增使用同一把类型行锁，避免校验和写入之间类型被停用。
        DictTypeDO parent = lockEnabledType(current.getDictType());
        if (!current.getDictType().equals(updateReqVO.getDictType())
                && !parent.getType().equals(updateReqVO.getDictType())) {
            throw exception(DICT_CODE_READ_ONLY);
        }

        // 旧库拼写差异单独核对，编辑展示时保留存储的类型与键值。
        DictDataDO updateObj = BeanUtils.toBean(updateReqVO, DictDataDO.class).setDictType(current.getDictType());
        if (dictDataMapper.updateById(updateObj) != 1) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        invalidateAfterCommit(parent.getType());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteDictData(Long id) {
        // 校验是否存在
        DictDataDO current = validateDictDataExists(id);

        // 删除字典数据
        if (dictDataMapper.deleteById(id) != 1) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        invalidateAfterCommit(current.getDictType());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictDataList(List<Long> ids) {
        if (CollUtil.isEmpty(ids) || ids.stream().anyMatch(Objects::isNull)) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        Set<Long> selected = new TreeSet<>(ids);
        List<DictDataDO> rows = dictDataMapper.selectByIds(selected);
        if (rows.size() != selected.size()) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        rows.forEach(row -> catalog.requireDynamic(row.getDictType()));
        // 校验后仍可能发生并发删除，影响行数不符时整批回滚。
        if (dictDataMapper.deleteByIds(selected) != selected.size()) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        rows.stream().map(DictDataDO::getDictType).distinct().forEach(DictDataServiceImpl::invalidateAfterCommit);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public long getDictDataCountByDictType(String dictType) {
        return dictDataMapper.selectCountByDictType(dictType);
    }

    /**
     * 校验字典数据值是否唯一。
     *
     * @param id 编号
     * @param dictType 字典类型
     * @param value 值
     * @since 1.0.0
     */
    @VisibleForTesting
    public void validateDictDataValueUnique(Long id, String dictType, String value) {
        if (id == null) {
            if (dictDataMapper.countUsedCode(dictType, value) > 0) {
                throw exception(DICT_DATA_VALUE_DUPLICATE);
            }
            return;
        }
        DictDataDO dictData = dictDataMapper.selectByDictTypeAndValue(dictType, value);
        if (dictData == null) {
            return;
        }
        if (!dictData.getDictDataId().equals(id)) {
            throw exception(DICT_DATA_VALUE_DUPLICATE);
        }
    }

    /**
     * 校验目标是当前租户可维护的动态项。
     *
     * @param id 动态记录编号
     * @return 已存在的动态记录
     * @since 1.0.0
     */
    @VisibleForTesting
    public DictDataDO validateDictDataExists(Long id) {
        if (id == null) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        DictDataDO dictData = dictDataMapper.selectById(id);
        if (dictData == null) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        catalog.requireDynamic(dictData.getDictType());
        return dictData;
    }

    /**
     * 在写事务内锁定动态类型，使用获锁后的状态决定是否允许新增或编辑。
     *
     * @param type 动态类型编码
     * @return 已锁定的启用类型
     * @since 1.0.0
     */
    @VisibleForTesting
    DictTypeDO lockEnabledType(String type) {
        DictTypeDO dictType = dictTypeService.lockDynamicType(type);
        if (dictType == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(dictType.getStatus())) {
            throw exception(DICT_TYPE_NOT_ENABLE);
        }
        return dictType;
    }

    /** 按父类型的原始编码分组。缺失或停用的类型只能回显，管理页仍展示选项本身的状态。 */
    private static void applyParent(DictDataDO row, DictTypeDO parent) {
        if (parent != null) {
            row.setDictType(parent.getType());
        }
        if (parent == null || !CommonStatusEnum.ENABLE.getStatus().equals(parent.getStatus())) {
            row.setStatus(CommonStatusEnum.DISABLE.getStatus());
        }
    }

    /** 与 Excel 反查共用空白规则，避免全角空格成为有效标签。 */
    private static void validateLabel(String label) {
        if (StrUtil.isBlank(label)) {
            throw invalidParamException("字典标签不能为空");
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateDictDataList(String dictType, Collection<String> values) {
        if (CollUtil.isEmpty(values)) {
            return;
        }
        Map<String, DictDataDO> dictDataMap = CollectionUtils.convertMap(
                getDictDataListByDictType(dictType), DictDataDO::getValue);
        values.forEach(value -> {
            DictDataDO dictData = dictDataMap.get(value);
            if (dictData == null) {
                throw exception(DICT_DATA_NOT_EXISTS);
            }
            if (!CommonStatusEnum.ENABLE.getStatus().equals(dictData.getStatus())) {
                throw exception(DICT_DATA_NOT_ENABLE, dictData.getLabel());
            }
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictDataDO getDictData(String dictType, String value) {
        return CollUtil.findOne(getDictDataListByDictType(dictType), row -> Objects.equals(value, row.getValue()));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictDataDO parseDictData(String dictType, String label) {
        if (StrUtil.isBlank(dictType)) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        if (StrUtil.isBlank(label)) {
            return null;
        }
        String normalized = StrUtil.trim(label);
        DictDataDO match = null;
        // 历史项也会被导出，先检查所有同名项，再决定匹配结果能否用于写入。
        for (DictDataDO row : getDictDataListByDictType(dictType)) {
            if (Objects.equals(normalized, StrUtil.trim(row.getLabel()))) {
                if (match != null) {
                    throw exception(DICT_LABEL_AMBIGUOUS);
                }
                match = row;
            }
        }
        return match != null && CommonStatusEnum.isEnable(match.getStatus()) ? match : null;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DictDataDO> getDictDataListByDictType(String dictType) {
        if (StrUtil.isBlank(dictType)) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        return getDictDataList(null, dictType);
    }

    /**
     * {@inheritDoc}
     * 标准项的身份和可选范围由枚举决定，租户只能调整展示。
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void saveDisplay(DictDataSaveReqVO request) {
        validateLabel(request.getLabel());
        String type = request.getDictType();
        String value = request.getValue();
        DictDataDO base = catalog.item(type, value);
        if (base == null) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        DictDataDO current = lockDisplay(type, value);
        if (request.getId() != null && (current == null || !request.getId().equals(current.getDictDataId()))) {
            throw exception(DICT_DISPLAY_CONFLICT);
        }
        checkDisplayVersion(request.getDisplayVersion(), current, base);
        // 兼容升级前单独停用的租户记录，恢复默认后才重新启用。
        Integer status = current != null && CommonStatusEnum.isDisable(current.getStatus())
                ? current.getStatus() : base.getStatus();
        if (!status.equals(request.getStatus())) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        DictDataDO diff = new DictDataDO().setDictType(type).setValue(value).setStatus(status)
                .setLabel(difference(request.getLabel(), base.getLabel()))
                .setSort(difference(request.getSort(), base.getSort()))
                .setColorType(difference(request.getColorType(), base.getColorType()))
                .setCssClass(difference(request.getCssClass(), base.getCssClass()))
                .setRemark(StrUtil.emptyToNull(request.getRemark()));
        if (diff.getSort() == null && diff.getLabel() == null && diff.getColorType() == null
                && diff.getCssClass() == null && diff.getRemark() == null && status.equals(base.getStatus())) {
            deleteDisplay(current);
        } else if (current == null) {
            try {
                dictDataMapper.insert(diff);
            } catch (DuplicateKeyException conflict) {
                throw exception(DICT_DISPLAY_CONFLICT);
            }
        } else if (dictDataMapper.updateById(diff.setDictDataId(current.getDictDataId())) != 1) {
            throw exception(DICT_DISPLAY_CONFLICT);
        }
        invalidateAfterCommit(type);
    }

    /** null 代表继承默认值，空字符串允许租户显式去掉颜色。 */
    private static <T> T difference(T value, T standard) {
        return Objects.equals(value, standard) ? null : value;
    }

    /**
     * {@inheritDoc}
     * 未设置差异时重复恢复不会创建数据。
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void resetDisplay(String dictType, String value) {
        resetDisplay(dictType, value, null);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void resetDisplay(String dictType, String value, String displayVersion) {
        DictDataDO base = catalog.item(dictType, value);
        if (base == null) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        DictDataDO current = lockDisplay(dictType, value);
        if (current != null) {
            checkDisplayVersion(displayVersion, current, base);
            deleteDisplay(current);
        }
        invalidateAfterCommit(dictType);
    }

    /** 持锁比较与管理页相同的生效值。旧客户端未传版本时保留原有写入契约。 */
    private static void checkDisplayVersion(String expected, DictDataDO current, DictDataDO base) {
        if (expected == null) {
            return;
        }
        if (current != null) {
            DictCatalog.inherit(current, base);
        }
        if (!expected.equals(DictCatalog.displayVersion(current == null ? base : current))) {
            throw exception(DICT_DISPLAY_CONFLICT);
        }
    }

    /** 仅允许真实租户操作自己的差异。事务内锁住已有记录，避免恢复和重建交错。 */
    private DictDataDO lockDisplay(String type, String value) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null || tenantId <= 0 || TenantContextHolder.isIgnore()) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        return dictDataMapper.selectOneForUpdate(DictDataDO::getDictType, type, DictDataDO::getValue, value);
    }

    /** 没有差异时重复恢复成功，已锁定的记录未删除则按冲突回滚。 */
    private void deleteDisplay(DictDataDO current) {
        if (current != null && dictDataMapper.deleteById(current.getDictDataId()) != 1) {
            throw exception(DICT_DISPLAY_CONFLICT);
        }
    }

    /**
     * 事务回滚时保留原索引，提交后只清理本租户变更的类型。
     *
     * @param type 字典类型
     * @since 1.0.0
     */
    private static void invalidateAfterCommit(String type) {
        JdbcUtils.executeAfterCommit(() -> DictFrameworkUtils.invalidate(type));
    }

}
