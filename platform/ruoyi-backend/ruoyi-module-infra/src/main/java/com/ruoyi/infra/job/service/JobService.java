package com.ruoyi.infra.job.service;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.job.model.vo.JobPageReqVO;
import com.ruoyi.infra.job.model.vo.JobSaveReqVO;
import com.ruoyi.infra.job.model.entity.JobDO;
import jakarta.validation.Valid;
import org.quartz.SchedulerException;

import java.util.List;

/**
 * 定时任务服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface JobService {

    /**
     * 校验处理器和调度范围，写入任务并在 Quartz 中注册触发器。注册成功后才标记为正常。
     *
     * @param createReqVO 调度配置，未指定执行范围时仅在所属租户运行
     * @return 持久化的任务编号，同时用于生成调度键
     * @throws ServiceException 表达式错误、处理器无效或重复、执行范围不允许
     * @throws SchedulerException Quartz 注册失败
     * @since 1.0.0
     */
    Long createJob(@Valid JobSaveReqVO createReqVO) throws SchedulerException;

    /**
     * 修改正常运行的任务并同步触发器。处理器名称是固定标识，不能通过编辑更换。
     *
     * @param updateReqVO 任务编号及新配置，执行范围为空时沿用原值
     * @throws ServiceException 任务不存在、状态不可编辑、处理器改变或调度配置无效
     * @throws SchedulerException Quartz 更新触发器失败
     * @since 1.0.0
     */
    void updateJob(@Valid JobSaveReqVO updateReqVO) throws SchedulerException;

    /**
     * 锁定任务后切换调度状态，重复提交相同状态会被拒绝。
     *
     * @param id 当前租户的任务编号
     * @param status 目标状态，仅允许正常或暂停
     * @throws ServiceException 任务不存在、目标状态非法或与当前相同
     * @throws SchedulerException Quartz 恢复或暂停调度失败
     * @since 1.0.0
     */
    void updateJobStatus(Long id, Integer status) throws SchedulerException;

    /**
     * 校验任务归属与执行范围后提交一次手动触发，方法返回时任务可能尚未执行。
     *
     * @param id 当前租户的任务编号
     * @throws ServiceException 任务不存在或执行范围不允许
     * @throws SchedulerException Quartz 未能接受本次触发请求
     * @since 1.0.0
     */
    void triggerJob(Long id) throws SchedulerException;

    /**
     * 按任务编号依次锁定当前范围内的任务，用数据库配置重建 Quartz 调度并恢复暂停状态。
     *
     * @throws SchedulerException 删除、重建或暂停调度失败。重试前需核对已同步的调度键
     * @since 1.0.0
     */
    void syncJob() throws SchedulerException;

    /**
     * 删除任务记录并按该任务的调度键移除 Quartz 调度。
     *
     * @param id 当前租户的任务编号
     * @throws ServiceException 任务不存在或当前租户不可见
     * @throws SchedulerException Quartz 删除失败，当前数据库事务回滚
     * @since 1.0.0
     */
    void deleteJob(Long id) throws SchedulerException;

    /**
     * 批量移除当前租户的任务和对应调度。
     *
     * @param ids 待删任务编号，忽略当前范围内未命中的编号
     * @throws SchedulerException Quartz 删除失败，重试前需核对先前已移除的调度
     * @since 1.0.0
     */
    void deleteJobList(List<Long> ids) throws SchedulerException;

    /**
     * 查询任务的持久化配置。
     *
     * @param id 当前租户的任务编号
     * @return 任务配置，未找到时返回 null
     * @since 1.0.0
     */
    JobDO getJob(Long id);

    /**
     * 分页读取当前租户的任务配置。
     *
     * @param pageReqVO 任务筛选条件和页码
     * @return 符合条件的任务及总数，无匹配时列表为空
     * @since 1.0.0
     */
    PageResult<JobDO> getJobPage(JobPageReqVO pageReqVO);

}
