package com.ruoyi.system.dict.service;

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
 * 字典数据 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class DictDataApiImpl implements DictDataApi {

    @Resource
    private DictDataService dictDataService;
    @Resource
    private DictTypeService dictTypeService;

    @Override
    public void validateDictDataList(String dictType, Collection<String> values) {
        dictDataService.validateDictDataList(dictType, values);
    }

    @Override
    public List<DictDataRespDTO> getDictDataList(String dictType) {
        List<DictDataDO> list = dictDataService.getDictDataListByDictType(dictType);
        return BeanUtils.toBean(list, DictDataRespDTO.class);
    }

    @Override
    public void validateDictTypeExists(String dictType) {
        if (dictTypeService.getDictType(dictType) == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
    }

}
