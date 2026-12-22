package com.ruoyi.system.dict.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * 字典数据服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DictDataService {

    /**
     * 创建字典数据。
     *
     * @param createReqVO 字典数据信息
     * @return 字典数据编号
     * @since 1.0.0
     */
    Long createDictData(DictDataSaveReqVO createReqVO);

    /**
     * 更新字典数据。
     *
     * @param updateReqVO 字典数据信息
     * @since 1.0.0
     */
    void updateDictData(DictDataSaveReqVO updateReqVO);

    /**
     * 删除字典数据。
     *
     * @param id 字典数据编号
     * @since 1.0.0
     */
    void deleteDictData(Long id);

    /**
     * 批量删除字典数据。
     *
     * @param ids 字典数据编号列表
     * @since 1.0.0
     */
    void deleteDictDataList(List<Long> ids);

    /**
     * 获取字典数据列表。
     *
     * @param status 状态
     * @param dictType 字典类型
     * @return 字典数据全列表
     * @since 1.0.0
     */
    List<DictDataDO> getDictDataList(@Nullable Integer status, @Nullable String dictType);

    /**
     * 获取字典数据分页列表。
     *
     * @param pageReqVO 分页请求
     * @return 字典数据分页列表
     * @since 1.0.0
     */
    PageResult<DictDataDO> getDictDataPage(DictDataPageReqVO pageReqVO);

    /**
     * 获取字典数据详情。
     *
     * @param id 字典数据编号
     * @return 字典数据
     * @since 1.0.0
     */
    DictDataDO getDictData(Long id);

    /**
     * 统计当前租户实际保存的字典记录，未定制的标准项不计入。
     *
     * @param dictType 字典类型
     * @return 数据数量
     * @since 1.0.0
     */
    long getDictDataCountByDictType(String dictType);

    /**
     * 校验字典数据们是否有效。如下情况，视为无效：
     * <p>
     * 1. 字典数据不存在
     * 2. 字典数据被禁用
     *
     * @param dictType 字典类型
     * @param values 字典数据值的数组
     * @since 1.0.0
     */
    void validateDictDataList(String dictType, Collection<String> values);

    /**
     * 获取指定的字典数据。
     *
     * @param dictType 字典类型
     * @param value 字典数据值
     * @return 字典数据
     * @since 1.0.0
     */
    DictDataDO getDictData(String dictType, String value);

    /**
     * 按启用标签查找唯一编码，没有匹配项返回 null，重名时拒绝反查。
     *
     * @param dictType 字典类型
     * @param label 字典数据标签
     * @return 唯一匹配且启用的字典项，未匹配或已停用时返回 null
     * @throws com.ruoyi.common.exception.ServiceException 标签在启用项和历史项中存在歧义
     * @since 1.0.0
     */
    DictDataDO parseDictData(String dictType, String label);

    /**
     * 获取指定数据类型的字典数据列表。
     *
     * @param dictType 字典类型
     * @return 字典数据列表
     * @since 1.0.0
     */
    List<DictDataDO> getDictDataListByDictType(String dictType);

    /**
     * 仅保存当前租户和标准定义不同的展示字段。
     *
     * @param request 标准项的类型、编码、完整展示配置及可选的原记录编号和展示版本
     * @throws com.ruoyi.common.exception.ServiceException 非标准项、状态变化或提交的编号及展示版本已失效
     * @since 1.0.0
     */
    void saveDisplay(DictDataSaveReqVO request);

    /**
     * 按类型及编码恢复标准展示。
     *
     * @param dictType 标准字典类型
     * @param value 标准编码
     *
     * @since 1.0.0
     */
    void resetDisplay(String dictType, String value);

    /**
     * 仅恢复编辑时看到的租户展示，已经恢复时重复调用仍成功。
     *
     * @param dictType 标准字典类型
     * @param value 标准编码
     * @param displayVersion 读取时的展示版本，旧调用方传 null
     * @throws com.ruoyi.common.exception.ServiceException 当前仍有差异且展示版本已变化
     * @since 1.0.0
     */
    void resetDisplay(String dictType, String value, String displayVersion);

}
