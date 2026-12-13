package com.ruoyi.workflow.engine.candidate.expression;

import com.ruoyi.common.util.number.NumberUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.Set;

import static com.ruoyi.common.util.collection.SetUtils.asSet;
import static java.util.Collections.emptySet;

/**
 * 分配给发起人的 Leader 审批的 Expression 流程表达式。
 * <p>
 * 目前 Leader 的定义是，发起人所在部门的 Leader
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Deprecated // 仅仅是表达式的示例，建议使用 BpmTaskCandidateStartUserDeptLeaderStrategy 替代
public class BpmTaskAssignLeaderExpression {

    /**
     * 后台用户跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserApi adminUserApi;
    /**
     * 部门跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptApi deptApi;

    /**
     * 流程实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceQueryService processInstanceQueryService;

    /**
     * 计算审批的候选人。
     *
     * @param execution 流程执行实体
     * @param level 指定级别
     * @return 指定级别的领导
     * @since 1.0.0
     */
    public Set<Long> calculateUsers(DelegateExecution execution, int level) {
        Assert.isTrue(level > 0, "level 必须大于 0");
        // 获得发起人
        ProcessInstance processInstance = processInstanceQueryService.getProcessInstance(execution.getProcessInstanceId());
        Long startUserId = NumberUtils.parseLong(processInstance.getStartUserId());
        // 获得对应 leve 的部门
        DeptRespDTO dept = null;
        for (int i = 0; i < level; i++) {
            // 获得 level 对应的部门
            if (dept == null) {
                dept = getStartUserDept(startUserId);
                if (dept == null) { // 找不到发起人的部门，所以无法使用该规则
                    return emptySet();
                }
            } else {
                DeptRespDTO parentDept = deptApi.getDept(dept.getParentId());
                if (parentDept == null) { // 找不到父级部门，所以只好结束寻找。原因是：例如说，级别比较高的人，所在部门层级比较少
                    break;
                }
                dept = parentDept;
            }
        }
        return dept.getLeaderUserId() != null ? asSet(dept.getLeaderUserId()) : emptySet();
    }

    /**
     * 获取发起人部门。
     *
     * @param startUserId 发起人编号
     * @return 发起人部门，未匹配时为 null
     * @since 1.0.0
     */
    private DeptRespDTO getStartUserDept(Long startUserId) {
        AdminUserRespDTO startUser = adminUserApi.getUser(startUserId);
        if (startUser.getDeptId() == null) { // 找不到部门，所以无法使用该规则
            return null;
        }
        return deptApi.getDept(startUser.getDeptId());
    }

}
