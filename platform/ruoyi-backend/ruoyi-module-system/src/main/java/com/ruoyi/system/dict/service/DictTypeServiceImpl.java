package com.ruoyi.system.dict.service;

import cn.hutool.core.util.StrUtil;
import com.google.common.annotations.VisibleForTesting;
import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.date.LocalDateTimeUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.common.util.object.PageUtils;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.mapper.DictTypeMapper;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.type.DictTypePageReqVO;
import com.ruoyi.system.dict.model.vo.type.DictTypeSaveReqVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 字典类型服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class DictTypeServiceImpl implements DictTypeService {

    /**
     * 查询类型下是否还存在字典项。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataMapper dictDataMapper;

    /**
     * 字典类型数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictTypeMapper dictTypeMapper;
    /** 模块已注册的标准定义。 */
    @Resource
    private DictCatalog catalog;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<DictTypeDO> getDictTypePage(DictTypePageReqVO pageReqVO) {
        String category = pageReqVO.getCategory();
        if (DictEnum.Category.DYNAMIC.name().equals(category)) {
            return dictTypeMapper.selectPage(pageReqVO);
        }
        List<DictTypeDO> list = catalog.mergeTypes(Collections.emptyList());
        // 枚举没有创建时间，指定时间范围时只从数据库分页。
        if (pageReqVO.getCreateTime() != null && pageReqVO.getCreateTime().length > 0) {
            return StrUtil.isBlank(category) ? dictTypeMapper.selectPage(pageReqVO) : PageResult.empty();
        }
        list.removeIf(row -> (StrUtil.isNotBlank(pageReqVO.getCategory())
                        && !catalog.category(row.getType()).name().equals(pageReqVO.getCategory()))
                || (StrUtil.isNotBlank(pageReqVO.getType()) && !StrUtil.containsIgnoreCase(row.getType(), pageReqVO.getType()))
                || (StrUtil.isNotBlank(pageReqVO.getName()) && !StrUtil.containsIgnoreCase(row.getName(), pageReqVO.getName()))
                || (pageReqVO.getStatus() != null && !pageReqVO.getStatus().equals(row.getStatus())));
        if (StrUtil.isBlank(category)) {
            return DictCatalog.appendStandardPage(pageReqVO, dictTypeMapper.selectPage(pageReqVO), list);
        }
        return PageUtils.buildPageResult(pageReqVO, list);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictTypeDO getDictType(Long id) {
        return dictTypeMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictTypeDO getDictType(String type) {
        DictTypeDO standard = catalog.type(type);
        return standard != null ? standard : dictTypeMapper.selectByType(type);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createDictType(DictTypeSaveReqVO createReqVO) {
        // 校验字典类型的名字的唯一性
        validateDictTypeNameUnique(null, createReqVO.getName());
        // 校验字典类型的类型的唯一性
        validateDictTypeUnique(null, createReqVO.getType());

        // 插入字典类型
        DictTypeDO dictType = BeanUtils.toBean(createReqVO, DictTypeDO.class);
        dictType.setDeletedTime(LocalDateTimeUtils.EMPTY); // 唯一索引，避免 null 值
        dictTypeMapper.insert(dictType.setDictTypeId(null));
        return dictType.getDictTypeId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateDictType(DictTypeSaveReqVO updateReqVO) {
        // 校验自己存在
        DictTypeDO current = validateDictTypeExists(updateReqVO.getId());
        if (!current.getType().equals(updateReqVO.getType())) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        // 校验字典类型的名字的唯一性
        validateDictTypeNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 校验字典类型的类型的唯一性
        validateDictTypeUnique(updateReqVO.getId(), updateReqVO.getType());

        // 更新字典类型
        DictTypeDO updateObj = BeanUtils.toBean(updateReqVO, DictTypeDO.class);
        dictTypeMapper.updateById(updateObj);
        DictFrameworkUtils.clearCache();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteDictType(Long id) {
        // 校验是否存在
        DictTypeDO dictType = validateDictTypeExists(id);
        // 校验是否有字典数据
        if (dictDataMapper.selectCountByDictType(dictType.getType()) > 0) {
            throw exception(DICT_TYPE_HAS_CHILDREN);
        }
        // 删除字典类型
        dictTypeMapper.updateToDelete(id, LocalDateTime.now());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteDictTypeList(List<Long> ids) {
        // 1. 校验是否有字典数据
        List<DictTypeDO> dictTypes = dictTypeMapper.selectByIds(ids);
        dictTypes.forEach(dictType -> {
            catalog.requireDynamic(dictType.getType());
            if (dictDataMapper.selectCountByDictType(dictType.getType()) > 0) {
                throw exception(DICT_TYPE_HAS_CHILDREN);
            }
        });

        // 2. 批量删除字典类型
        LocalDateTime now = LocalDateTime.now();
        ids.forEach(id -> dictTypeMapper.updateToDelete(id, now));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DictTypeDO> getDictTypeList() {
        return catalog.mergeTypes(dictTypeMapper.selectList());
    }

    /**
     * 校验字典类型名称是否唯一。
     *
     * @param id 编号
     * @param name 名称
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateDictTypeNameUnique(Long id, String name) {
        DictTypeDO dictType = dictTypeMapper.selectByName(name);
        if (dictType == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的字典类型
        if (id == null) {
            throw exception(DICT_TYPE_NAME_DUPLICATE);
        }
        if (!dictType.getDictTypeId().equals(id)) {
            throw exception(DICT_TYPE_NAME_DUPLICATE);
        }
    }

    /**
     * 校验字典类型是否唯一。
     *
     * @param id 编号
     * @param type 类型
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateDictTypeUnique(Long id, String type) {
        catalog.requireDynamic(type);
        DictTypeDO dictType = dictTypeMapper.selectByType(type);
        if (dictType == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的字典类型
        if (id == null) {
            throw exception(DICT_TYPE_TYPE_DUPLICATE);
        }
        if (!dictType.getDictTypeId().equals(id)) {
            throw exception(DICT_TYPE_TYPE_DUPLICATE);
        }
    }

    /**
     * 校验字典类型是否存在。
     *
     * @param id 编号
     * @return 允许维护的动态字典类型
     * @since 1.0.0
     */
    @VisibleForTesting
    DictTypeDO validateDictTypeExists(Long id) {
        if (id == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        DictTypeDO dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        catalog.requireDynamic(dictType.getType());
        return dictType;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictTypeDO lockDynamicType(String type) {
        catalog.requireDynamic(type);
        return dictTypeMapper.selectOneForUpdate(DictTypeDO::getType, type);
    }

}
