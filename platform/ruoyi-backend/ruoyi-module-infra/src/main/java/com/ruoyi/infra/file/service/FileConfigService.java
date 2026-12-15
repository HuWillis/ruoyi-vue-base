package com.ruoyi.infra.file.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.file.model.vo.config.FileConfigPageReqVO;
import com.ruoyi.infra.file.model.vo.config.FileConfigSaveReqVO;
import com.ruoyi.infra.file.model.entity.FileConfigDO;
import com.ruoyi.infra.file.storage.client.FileClient;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 文件配置服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface FileConfigService {

    /**
     * 创建文件配置。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createFileConfig(@Valid FileConfigSaveReqVO createReqVO);

    /**
     * 更新文件配置。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateFileConfig(@Valid FileConfigSaveReqVO updateReqVO);

    /**
     * 更新文件配置为 Master。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void updateFileConfigMaster(Long id);

    /**
     * 删除文件配置。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteFileConfig(Long id);

    /**
     * 批量删除文件配置。
     *
     * @param ids 编号列表
     * @since 1.0.0
     */
    void deleteFileConfigList(List<Long> ids);

    /**
     * 获取文件配置。
     *
     * @param id 编号
     * @return 文件配置
     * @since 1.0.0
     */
    FileConfigDO getFileConfig(Long id);

    /**
     * 获取文件配置分页。
     *
     * @param pageReqVO 分页查询
     * @return 文件配置分页
     * @since 1.0.0
     */
    PageResult<FileConfigDO> getFileConfigPage(FileConfigPageReqVO pageReqVO);

    /**
     * 测试文件配置是否正确，通过上传文件。
     *
     * @param id 编号
     * @return 文件 URL
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    String testFileConfig(Long id) throws Exception;

    /**
     * 获取指定编号的文件客户端。
     *
     * @param id 配置编号
     * @return 文件客户端
     * @since 1.0.0
     */
    FileClient getFileClient(Long id);

    /**
     * 获取 Master 文件客户端。
     *
     * @return 文件客户端
     * @since 1.0.0
     */
    FileClient getMasterFileClient();

}
