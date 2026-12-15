package com.ruoyi.system.sms.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.sms.model.vo.log.SmsLogPageReqVO;
import com.ruoyi.system.sms.model.entity.SmsLogDO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 短信日志服务接口。
 * <p>
 * 上游版本记录为 13:48 2021/3/2。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SmsLogService {

    /**
     * 创建短信日志。
     *
     * @param mobile 手机号
     * @param userId 用户编号
     * @param userType 用户类型
     * @param isSend 是否发送
     * @param template 短信模板
     * @param templateContent 短信内容
     * @param templateParams 短信参数
     * @return 发送日志编号
     * @since 1.0.0
     */
    Long createSmsLog(String mobile, Long userId, Integer userType, Boolean isSend,
                      SmsTemplateDO template, String templateContent, Map<String, Object> templateParams);

    /**
     * 更新日志的发送结果。
     *
     * @param id 日志编号
     * @param success 发送是否成功
     * @param apiSendCode 短信 API 发送结果的编码
     * @param apiSendMsg 短信 API 发送失败的提示
     * @param apiRequestId 短信 API 发送返回的唯一请求 ID
     * @param apiSerialNo 短信 API 发送返回的序号
     * @since 1.0.0
     */
    void updateSmsSendResult(Long id, Boolean success,
                             String apiSendCode, String apiSendMsg,
                             String apiRequestId, String apiSerialNo);

    /**
     * 更新日志的接收结果。
     *
     * @param channelCode 回调入口绑定的供应商编码
     * @param id 日志编号
     * @param apiSerialNo 发送编号
     * @param success 是否接收成功
     * @param receiveTime 用户接收时间
     * @param apiReceiveCode API 接收结果的编码
     * @param apiReceiveMsg API 接收结果的说明
     * @since 1.0.0
     */
    void updateSmsReceiveResult(String channelCode, Long id, String apiSerialNo, Boolean success,
                                LocalDateTime receiveTime, String apiReceiveCode, String apiReceiveMsg);

    /**
     * 获取短信日志。
     *
     * @param id 日志编号
     * @return 短信日志
     * @since 1.0.0
     */
    SmsLogDO getSmsLog(Long id);

    /**
     * 获取短信日志分页。
     *
     * @param pageReqVO 分页查询
     * @return 短信日志分页
     * @since 1.0.0
     */
    PageResult<SmsLogDO> getSmsLogPage(SmsLogPageReqVO pageReqVO);

}
