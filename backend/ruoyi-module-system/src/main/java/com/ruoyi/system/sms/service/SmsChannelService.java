package com.ruoyi.system.sms.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.sms.model.vo.channel.SmsChannelPageReqVO;
import com.ruoyi.system.sms.model.vo.channel.SmsChannelSaveReqVO;
import com.ruoyi.system.sms.model.entity.SmsChannelDO;
import com.ruoyi.system.sms.gateway.client.SmsClient;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 短信渠道服务接口。
 * <p>
 * 上游版本记录为 2021/1/25 9:24。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SmsChannelService {

    /**
     * 创建短信渠道。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createSmsChannel(@Valid SmsChannelSaveReqVO createReqVO);

    /**
     * 更新短信渠道。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateSmsChannel(@Valid SmsChannelSaveReqVO updateReqVO);

    /**
     * 删除短信渠道。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteSmsChannel(Long id);

    /**
     * 批量删除短信渠道。
     *
     * @param ids 编号数组
     * @since 1.0.0
     */
    void deleteSmsChannelList(List<Long> ids);

    /**
     * 获取短信渠道。
     *
     * @param id 编号
     * @return 短信渠道
     * @since 1.0.0
     */
    SmsChannelDO getSmsChannel(Long id);

    /**
     * 获取所有短信渠道列表。
     *
     * @return 短信渠道列表
     * @since 1.0.0
     */
    List<SmsChannelDO> getSmsChannelList();

    /**
     * 获取短信渠道分页。
     *
     * @param pageReqVO 分页查询
     * @return 短信渠道分页
     * @since 1.0.0
     */
    PageResult<SmsChannelDO> getSmsChannelPage(SmsChannelPageReqVO pageReqVO);

    /**
     * 获取短信客户端。
     *
     * @param id 编号
     * @return 短信客户端
     * @since 1.0.0
     */
    SmsClient getSmsClient(Long id);

    /**
     * 获取短信客户端。
     *
     * @param code 编码
     * @return 短信客户端
     * @since 1.0.0
     */
    SmsClient getSmsClient(String code);

}
