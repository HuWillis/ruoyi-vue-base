package com.ruoyi.system.logger.api;

import com.ruoyi.framework.operatelog.spi.OperateLogCommonApi;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.logger.api.dto.OperateLogPageReqDTO;
import com.ruoyi.system.logger.api.dto.OperateLogRespDTO;

/**
 * 操作日志跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface OperateLogApi extends OperateLogCommonApi {

    /**
     * 获取指定模块的指定数据的操作日志分页。
     *
     * @param pageReqDTO 请求
     * @return 操作日志分页
     * @since 1.0.0
     */
    PageResult<OperateLogRespDTO> getOperateLogPage(OperateLogPageReqDTO pageReqDTO);

}
