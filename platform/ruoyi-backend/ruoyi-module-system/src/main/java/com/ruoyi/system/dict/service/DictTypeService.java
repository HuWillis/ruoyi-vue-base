package com.ruoyi.system.dict.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.dict.model.vo.type.DictTypePageReqVO;
import com.ruoyi.system.dict.model.vo.type.DictTypeSaveReqVO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;

import java.util.List;

/**
 * 字典类型服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DictTypeService {

    /**
     * 创建字典类型。
     *
     * @param createReqVO 字典类型信息
     * @return 字典类型编号
     * @since 1.0.0
     */
    Long createDictType(DictTypeSaveReqVO createReqVO);

    /**
     * 更新字典类型。
     *
     * @param updateReqVO 字典类型信息
     * @since 1.0.0
     */
    void updateDictType(DictTypeSaveReqVO updateReqVO);

    /**
     * 删除字典类型。
     *
     * @param id 字典类型编号
     * @since 1.0.0
     */
    void deleteDictType(Long id);

    /**
     * 批量删除字典类型。
     *
     * @param ids 字典类型编号列表
     * @since 1.0.0
     */
    void deleteDictTypeList(List<Long> ids);

    /**
     * 获取字典类型分页列表。
     *
     * @param pageReqVO 分页请求
     * @return 字典类型分页列表
     * @since 1.0.0
     */
    PageResult<DictTypeDO> getDictTypePage(DictTypePageReqVO pageReqVO);

    /**
     * 获取字典类型详情。
     *
     * @param id 字典类型编号
     * @return 字典类型
     * @since 1.0.0
     */
    DictTypeDO getDictType(Long id);

    /**
     * 获取字典类型详情。
     *
     * @param type 字典类型
     * @return 字典类型详情
     * @since 1.0.0
     */
    DictTypeDO getDictType(String type);

    /**
     * 获取全部字典类型列表。
     *
     * @return 字典类型列表
     * @since 1.0.0
     */
    List<DictTypeDO> getDictTypeList();

    /**
     * 新增动态项前锁定本租户的类型行，在同一事务内检查历史编码和写入。
     *
     * @param type 动态类型编码
     * @return 当前类型，不存在返回 null
     * @since 1.0.0
     */
    DictTypeDO lockDynamicType(String type);

}
