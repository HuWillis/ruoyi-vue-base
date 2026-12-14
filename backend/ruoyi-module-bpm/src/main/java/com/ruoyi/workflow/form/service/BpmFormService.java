package com.ruoyi.workflow.form.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.workflow.form.model.vo.BpmFormPageReqVO;
import com.ruoyi.workflow.form.model.vo.BpmFormSaveReqVO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * 动态表单服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmFormService {

    /**
     * 创建动态表单。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createForm(@Valid BpmFormSaveReqVO createReqVO);

    /**
     * 更新动态表单。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateForm(@Valid BpmFormSaveReqVO updateReqVO);

    /**
     * 删除动态表单。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteForm(Long id);

    /**
     * 获取动态表单。
     *
     * @param id 编号
     * @return 动态表单
     * @since 1.0.0
     */
    BpmFormDO getForm(Long id);

    /**
     * 获取动态表单列表。
     *
     * @return 动态表单列表
     * @since 1.0.0
     */
    List<BpmFormDO> getFormList();

    /**
     * 获取动态表单列表。
     *
     * @param ids 编号
     * @return 动态表单列表
     * @since 1.0.0
     */
    List<BpmFormDO> getFormList(Collection<Long> ids);

    /**
     * 获取动态表单 Map。
     *
     * @param ids 编号
     * @return 动态表单 Map
     * @since 1.0.0
     */
    default Map<Long, BpmFormDO> getFormMap(Collection<Long> ids) {
        return CollectionUtils.convertMap(this.getFormList(ids), BpmFormDO::getFormId);
    }

    /**
     * 获取动态表单分页。
     *
     * @param pageReqVO 分页查询
     * @return 动态表单分页
     * @since 1.0.0
     */
    PageResult<BpmFormDO> getFormPage(BpmFormPageReqVO pageReqVO);

}
