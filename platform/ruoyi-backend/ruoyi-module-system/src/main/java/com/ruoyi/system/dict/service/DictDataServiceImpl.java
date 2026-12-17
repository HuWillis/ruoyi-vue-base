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
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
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
        // 停用类型保留历史值，批量查询时只加载一次类型列表。
        if (type == null) {
            Set<String> disabled = dictTypeService.getDictTypeList().stream()
                    .filter(row -> CommonStatusEnum.isDisable(row.getStatus()))
                    .map(DictTypeDO::getType).collect(Collectors.toSet());
            list.stream().filter(row -> disabled.contains(row.getDictType()))
                    .forEach(row -> row.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        } else if (catalog.category(type) == DictEnum.Category.DYNAMIC) {
            DictTypeDO dynamic = dictTypeService.getDictType(type);
            if (dynamic != null && CommonStatusEnum.isDisable(dynamic.getStatus())) {
                list.forEach(row -> row.setStatus(CommonStatusEnum.DISABLE.getStatus()));
            }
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
            return dictDataMapper.selectDynamicPage(pageReqVO, catalog.codes());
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
        return row == null || catalog.category(row.getDictType()) == DictEnum.Category.DYNAMIC
                ? row : getDictData(row.getDictType(), row.getValue());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDictData(DictDataSaveReqVO createReqVO) {
        // 同一租户、同一动态类型串行分配编码，历史项与有效项一起检查。
        catalog.requireDynamic(createReqVO.getDictType());
        validateEnabledType(dictTypeService.lockDynamicType(createReqVO.getDictType()));
        // 校验字典数据的值的唯一性
        validateDictDataValueUnique(null, createReqVO.getDictType(), createReqVO.getValue());

        // 插入动态字典项
        DictDataDO dictData = BeanUtils.toBean(createReqVO, DictDataDO.class);
        dictDataMapper.insert(dictData.setDictDataId(null));
        // 提交之前其他请求仍可能读到旧值，提交成功再清除索引。
        JdbcUtils.executeAfterCommit(DictFrameworkUtils::clearCache);
        return dictData.getDictDataId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateDictData(DictDataSaveReqVO updateReqVO) {
        // 校验自己存在
        DictDataDO current = validateDictDataExists(updateReqVO.getId());
        if (!current.getDictType().equals(updateReqVO.getDictType()) || !current.getValue().equals(updateReqVO.getValue())) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        // 校验字典类型有效
        validateDictTypeExists(updateReqVO.getDictType());

        // 更新动态字典项
        DictDataDO updateObj = BeanUtils.toBean(updateReqVO, DictDataDO.class);
        if (dictDataMapper.updateById(updateObj) != 1) {
            throw exception(DICT_DATA_NOT_EXISTS);
        }
        DictFrameworkUtils.clearCache();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteDictData(Long id) {
        // 校验是否存在
        validateDictDataExists(id);

        // 删除字典数据
        dictDataMapper.deleteById(id);
        DictFrameworkUtils.clearCache();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteDictDataList(List<Long> ids) {
        dictDataMapper.selectByIds(ids).forEach(row -> catalog.requireDynamic(row.getDictType()));
        dictDataMapper.deleteByIds(ids);
        DictFrameworkUtils.clearCache();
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
     * 校验字典类型是否存在。
     *
     * @param type 类型
     * @since 1.0.0
     */
    @VisibleForTesting
    public void validateDictTypeExists(String type) {
        validateEnabledType(dictTypeService.getDictType(type));
    }

    /** 动态字典只能在类型启用时维护选项。 */
    private void validateEnabledType(DictTypeDO dictType) {
        if (dictType == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(dictType.getStatus())) {
            throw exception(DICT_TYPE_NOT_ENABLE);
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
        DictDataDO match = null;
        for (DictDataDO row : getDictDataList(CommonStatusEnum.ENABLE.getStatus(), dictType)) {
            if (Objects.equals(StrUtil.trim(label), StrUtil.trim(row.getLabel()))) {
                if (match != null) {
                    throw exception(DICT_LABEL_AMBIGUOUS);
                }
                match = row;
            }
        }
        return match;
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
     * 标准项的身份和可选范围由枚举决定，租户只能调整展示。
     *
     * @since 1.0.0
     */
    @Override
    public void saveDisplay(DictDataSaveReqVO request) {
        String type = request.getDictType();
        String value = request.getValue();
        DictDataDO base = catalog.item(type, value);
        if (base == null) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        DictDataDO current = dictDataMapper.selectByDictTypeAndValue(type, value);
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
            if (current != null) {
                dictDataMapper.deleteById(current.getDictDataId());
            }
        } else if (current == null) {
            try {
                dictDataMapper.insert(diff);
            } catch (DuplicateKeyException conflict) {
                throw exception(DICT_DISPLAY_CONFLICT);
            }
        } else if (dictDataMapper.updateById(diff.setDictDataId(current.getDictDataId())) != 1) {
            throw exception(DICT_DISPLAY_CONFLICT);
        }
        DictFrameworkUtils.clearCache();
    }

    /** null 代表继承默认值，空字符串允许租户显式去掉颜色。 */
    private static <T> T difference(T value, T standard) {
        return Objects.equals(value, standard) ? null : value;
    }

    /**
     * 未设置差异时重复恢复不会创建数据。
     *
     * @since 1.0.0
     */
    @Override
    public void resetDisplay(String dictType, String value) {
        if (!catalog.isStandardItem(dictType, value)) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        DictDataDO current = dictDataMapper.selectByDictTypeAndValue(dictType, value);
        if (current != null) {
            dictDataMapper.deleteById(current.getDictDataId());
            DictFrameworkUtils.clearCache();
        }
    }

}
