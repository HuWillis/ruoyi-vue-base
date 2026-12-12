package com.ruoyi.workflow.task.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 附件类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmAttachmentTypeEnum {

    /**
     * 用户任务附件。
     *
     * @since 1.0.0
     */
    TASK_ATTACHMENT("1", "用户任务附件");

    /**
     * 操作类型。
     *
     * <p>
     * 由于 BPM attachment 类型为 String，所以这里就不使用 Integer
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
}
