package com.ruoyi.system.sms.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.sms.model.entity.SmsCodeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护短信验证码记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface SmsCodeMapper extends BaseMapperX<SmsCodeDO> {

    /**
     * 获取手机号的最后一个手机验证码。
     *
     * @param mobile 手机号
     * @param code 验证码 选填
     * @param scene 发送场景，选填
     * @return 手机验证码
     * @since 1.0.0
     */
    default SmsCodeDO selectLastByMobile(String mobile, String code, Integer scene) {
        return selectFirstOne(new LambdaQueryWrapperX<SmsCodeDO>()
                .eq(SmsCodeDO::getMobile, mobile)
                .eq(scene != null, SmsCodeDO::getScene, scene)
                .eq(code != null, SmsCodeDO::getCode, code)
                .orderByDesc(SmsCodeDO::getSmsCodeId));
    }

    /**
     * 按编号和是否已使用更新记录。
     *
     * @param id 短信验证码编号
     * @param whereUsed 使用位置
     * @param updateObj 手机验证码持久化对象
     * @return 受影响的记录数
     * @since 1.0.0
     */
    default int updateByIdAndUsed(Long id, Boolean whereUsed, SmsCodeDO updateObj) {
        return update(updateObj, new LambdaQueryWrapperX<SmsCodeDO>()
                .eq(SmsCodeDO::getSmsCodeId, id)
                .eq(SmsCodeDO::getUsed, whereUsed));
    }

}
