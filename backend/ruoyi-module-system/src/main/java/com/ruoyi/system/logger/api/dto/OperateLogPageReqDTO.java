package com.ruoyi.system.logger.api.dto;

import com.ruoyi.common.model.PageParam;
import lombok.Data;

/**
 * 操作日志分页 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class OperateLogPageReqDTO extends PageParam {

    /**
     * 模块类型。
     *
     * @since 1.0.0
     */
    private String type;
    /**
     * 模块数据编号。
     *
     * @since 1.0.0
     */
    private Long bizId;

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;

}
