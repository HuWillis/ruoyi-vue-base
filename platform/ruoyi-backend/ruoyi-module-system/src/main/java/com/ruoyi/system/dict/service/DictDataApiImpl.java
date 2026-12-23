package com.ruoyi.system.dict.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.dict.spi.DictDataValidator;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_TYPE_NOT_ENABLE;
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
     * 导入落库时重新读取有效状态，独立于文件解析和导出缓存。
     *
     * @return 当前批次的校验器，缺少租户上下文时逐行检查
     * @since 1.0.0
     */
    @Override
    public DictDataValidator forImport() {
        Long tenantId = getDictTenantId();
        if (tenantId == null) {
            return this;
        }
        return new DictDataValidator() {
            /** 每个导入调用独享，首次遇到类型时才读取。 */
            private final Map<String, DictValueIndex> indexes = new HashMap<>();

            /**
             * {@inheritDoc}
             * 绑定检查始终使用当前类型状态。
             *
             * @since 1.0.0
             */
            @Override
            public void validateDictTypeEnabled(String dictType) {
                DictDataApiImpl.this.validateDictTypeEnabled(dictType);
            }

            /**
             * {@inheritDoc}
             * 切换租户或忽略租户时禁止沿用原有索引。
             *
             * @since 1.0.0
             */
            @Override
            public void validateDictDataList(String dictType, Collection<String> values) {
                if (CollUtil.isEmpty(values)) {
                    return;
                }
                if (!tenantId.equals(getDictTenantId())) {
                    DictDataApiImpl.this.validateDictDataList(dictType, values);
                    return;
                }
                indexes.computeIfAbsent(dictType, type ->
                        new DictValueIndex(dictDataService.getDictDataListByDictType(type))).validate(values);
            }
        };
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
    public void validateDictTypeEnabled(String dictType) {
        // 数据库排序规则可能忽略大小写，保存的绑定必须与前端索引使用相同的类型编码。
        DictTypeDO type = StrUtil.isBlank(dictType) ? null : dictTypeService.getDictType(dictType);
        if (type == null || !dictType.equals(type.getType())) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(type.getStatus())) {
            throw exception(DICT_TYPE_NOT_ENABLE);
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
