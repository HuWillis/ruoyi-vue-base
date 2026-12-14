package com.ruoyi.system.dict.service;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.dict.api.DictDataApi;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.service.DictDataService;
import com.ruoyi.system.dict.service.DictTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_TYPE_NOT_EXISTS;

/**
 * 字典数据跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class DictDataApiImpl implements DictDataApi {

    /**
     * 字典数据服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataService dictDataService;
    /**
     * 字典类型服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictTypeService dictTypeService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateDictDataList(String dictType, Collection<String> values) {
        dictDataService.validateDictDataList(dictType, values);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DictDataRespDTO> getDictDataList(String dictType) {
        List<DictDataDO> list = dictDataService.getDictDataListByDictType(dictType);
        return BeanUtils.toBean(list, DictDataRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateDictTypeExists(String dictType) {
        if (dictTypeService.getDictType(dictType) == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long getDictTenantId() {
        return TenantContextHolder.isIgnore() ? null : TenantContextHolder.getTenantId();
    }

}
