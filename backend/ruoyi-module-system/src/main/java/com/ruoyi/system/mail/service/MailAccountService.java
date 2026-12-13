package com.ruoyi.system.mail.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.mail.model.vo.account.MailAccountPageReqVO;
import com.ruoyi.system.mail.model.vo.account.MailAccountSaveReqVO;
import com.ruoyi.system.mail.model.entity.MailAccountDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 邮箱账号服务接口。
 * <p>
 * 上游版本记录为 2022-03-21。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface MailAccountService {

    /**
     * 创建邮箱账号。
     *
     * @param createReqVO 邮箱账号信息
     * @return 编号
     * @since 1.0.0
     */
    Long createMailAccount(@Valid MailAccountSaveReqVO createReqVO);

    /**
     * 修改邮箱账号。
     *
     * @param updateReqVO 邮箱账号信息
     * @since 1.0.0
     */
    void updateMailAccount(@Valid MailAccountSaveReqVO updateReqVO);

    /**
     * 删除邮箱账号。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteMailAccount(Long id);

    /**
     * 批量删除邮箱账号。
     *
     * @param ids 编号列表
     * @since 1.0.0
     */
    void deleteMailAccountList(List<Long> ids);

    /**
     * 获取邮箱账号信息。
     *
     * @param id 编号
     * @return 邮箱账号信息
     * @since 1.0.0
     */
    MailAccountDO getMailAccount(Long id);

    /**
     * 从缓存中获取邮箱账号。
     *
     * @param id 编号
     * @return 邮箱账号
     * @since 1.0.0
     */
    MailAccountDO getMailAccountFromCache(Long id);

    /**
     * 获取邮箱账号分页信息。
     *
     * @param pageReqVO 邮箱账号分页参数
     * @return 邮箱账号分页信息
     * @since 1.0.0
     */
    PageResult<MailAccountDO> getMailAccountPage(MailAccountPageReqVO pageReqVO);

    /**
     * 获取邮箱数组信息。
     *
     * @return 邮箱账号信息数组
     * @since 1.0.0
     */
    List<MailAccountDO> getMailAccountList();

}
