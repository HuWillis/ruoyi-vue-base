package com.ruoyi.workflow.comment.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程任务的 Comment 评论类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "bpm_comment_type", name = "流程评论类型",
        category = DictEnum.Category.BUSINESS, code = "type", label = "name")
public enum BpmCommentTypeEnum {

    /**
     * 评论。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 0)
    COMMENT("0", "评论", "{}"),
    /**
     * 审批通过，原因是：{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 1)
    APPROVE("1", "审批通过", "审批通过，原因是：{}"),
    /**
     * 审批不通过：原因是：{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "danger", sort = 2)
    REJECT("2", "不通过", "审批不通过：原因是：{}"),
    /**
     * 系统自动取消，原因是：{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 3)
    CANCEL("3", "已取消", "系统自动取消，原因是：{}"),
    /**
     * 任务被退回，原因是：{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "warning", sort = 4)
    RETURN("4", "退回", "任务被退回，原因是：{}"),
    /**
     * [{}]将任务委派给[{}]，委派理由为:{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 5)
    DELEGATE_START("5", "委派发起", "[{}]将任务委派给[{}]，委派理由为:{}"),
    /**
     * [{}]完成委派任务，任务重新回到[{}]手中，审批建议为:{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 6)
    DELEGATE_END("6", "委派完成", "[{}]完成委派任务，任务重新回到[{}]手中，审批建议为:{}"),
    /**
     * [{}]将任务转派给[{}]，转派理由为:{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "warning", sort = 7)
    TRANSFER("7", "转派", "[{}]将任务转派给[{}]，转派理由为:{}"),
    /**
     * [{}]{}给了[{}]，理由为：{}。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 8)
    ADD_SIGN("8", "加签", "[{}]{}给了[{}]，理由为：{}"),
    /**
     * [{}]操作了【减签】,审批人[{}]的任务被取消。
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 9)
    SUB_SIGN("9", "减签", "[{}]操作了【减签】,审批人[{}]的任务被取消"),
    /**
     * 退回目标处理人修改后重新提交。
     *
     * @since 1.0.0
     */
    RESUBMIT("10", "重新提交", "退回目标处理人修改后重新提交"),
    ;

    /**
     * 操作类型。
     * <p>
     * 由于 BPM Comment 类型为 String，所以这里就不使用 Integer
     *
     * @since 1.0.0
     */
    private final String type;
    /**
     * 操作名字。
     *
     * @since 1.0.0
     */
    private final String name;
    /**
     * 操作描述。
     *
     * @since 1.0.0
     */
    private final String comment;

    /**
     * 格式化审批意见。
     *
     * @param params 参数集合
     * @return 处理后的字符串
     * @since 1.0.0
     */
    public String formatComment(Object... params) {
        return StrUtil.format(comment, params);
    }

}
