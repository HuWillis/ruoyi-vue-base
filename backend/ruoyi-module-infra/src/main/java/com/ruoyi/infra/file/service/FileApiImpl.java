package com.ruoyi.infra.file.service;

import com.ruoyi.infra.file.api.FileApi;

import com.ruoyi.infra.file.service.FileService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 文件跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class FileApiImpl implements FileApi {

    /**
     * 文件服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private FileService fileService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String createFile(byte[] content, String name, String directory, String type) {
        return fileService.createFile(content, name, directory, type);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String presignGetUrl(String url, Integer expirationSeconds) {
        return fileService.presignGetUrl(url, expirationSeconds);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<String> presignGetUrlList(List<String> urls, Integer expirationSeconds) {
        return fileService.presignGetUrlList(urls, expirationSeconds);
    }

}
