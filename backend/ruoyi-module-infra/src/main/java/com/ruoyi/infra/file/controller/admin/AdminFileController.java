package com.ruoyi.infra.file.controller.admin;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.http.HttpUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.infra.file.model.vo.FileCreateReqVO;
import com.ruoyi.infra.file.model.vo.FileRespVO;
import com.ruoyi.infra.file.model.vo.FilePageReqVO;
import com.ruoyi.infra.file.model.vo.FileUploadReqVO;
import com.ruoyi.infra.file.model.vo.FilePresignedUrlRespVO;
import com.ruoyi.infra.file.model.entity.FileDO;
import com.ruoyi.infra.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.infra.file.storage.utils.FileTypeUtils.writeAttachment;

/**
 * 管理端文件存储接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 文件存储")
@RestController("fileController")
@RequestMapping("/infra/file")
@Validated
@Slf4j
public class AdminFileController {

    /**
     * 文件服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private FileService fileService;

    /**
     * 上传文件。
     *
     * @param uploadReqVO 上传文件 请求参数
     * @return 封装处理结果的统一响应
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "模式一：后端上传文件")
    @Parameter(name = "file", description = "文件附件", required = true,
            schema = @Schema(type = "string", format = "binary"))
    public CommonResult<String> uploadFile(@Valid FileUploadReqVO uploadReqVO) throws Exception {
        MultipartFile file = uploadReqVO.getFile();
        // 边读边写到文件存储器，不把整个文件读入内存
        try (InputStream content = file.getInputStream()) {
            return success(fileService.createFile(content, file.getSize(), file.getOriginalFilename(),
                    uploadReqVO.getDirectory(), file.getContentType()));
        }
    }

    /**
     * 获取文件预签名地址（上传）
     *
     * @param name 文件名称
     * @param directory 文件目录
     * @return 文件预签名地址（上传）
     * @since 1.0.0
     */
    @GetMapping("/presigned-url")
    @Operation(summary = "获取文件预签名地址（上传）", description = "模式二：前端上传文件：用于前端直接上传七牛、阿里云 OSS 等文件存储器")
    @Parameters({
            @Parameter(name = "name", description = "文件名称", required = true),
            @Parameter(name = "directory", description = "文件目录")
    })
    public CommonResult<FilePresignedUrlRespVO> getFilePresignedUrl(
            @RequestParam("name") String name,
            @RequestParam(value = "directory", required = false) String directory) {
        return success(fileService.presignPutUrl(name, directory));
    }

    /**
     * 创建文件。
     *
     * @param createReqVO 管理端文件创建
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建文件", description = "模式二：前端上传文件：配合 presigned-url 接口，记录上传了上传的文件")
    public CommonResult<Long> createFile(@Valid @RequestBody FileCreateReqVO createReqVO) {
        return success(fileService.createFile(createReqVO));
    }

    /**
     * 获取文件。
     *
     * @param id 编号
     * @return 文件
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得文件")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:file:query')")
    public CommonResult<FileRespVO> getFile(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(fileService.getFile(id), FileRespVO.class));
    }

    /**
     * 删除文件。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除文件")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:file:delete')")
    public CommonResult<Boolean> deleteFile(@RequestParam("id") Long id) throws Exception {
        fileService.deleteFile(id);
        return success(true);
    }

    /**
     * 批量删除文件。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除文件")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:file:delete')")
    public CommonResult<Boolean> deleteFileList(@RequestParam("ids") List<Long> ids) throws Exception {
        fileService.deleteFileList(ids);
        return success(true);
    }

    /**
     * 下载文件。
     *
     * @param request 当前 HTTP 请求
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @param configId 配置编号
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    @GetMapping("/{configId}/get/**")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "下载文件")
    @Parameter(name = "configId", description = "配置编号", required = true)
    public void getFileContent(HttpServletRequest request,
                               HttpServletResponse response,
                               @PathVariable("configId") Long configId) throws Exception {
        // 获取请求的路径
        String path = StrUtil.subAfter(request.getRequestURI(), "/get/", false);
        if (StrUtil.isEmpty(path)) {
            throw new IllegalArgumentException("结尾的 path 路径必须传递");
        }
        // 解码，解决中文、%、+ 等特殊字符路径的问题
        // https://gitee.com/zhijiantianya/ruoyi-vue-pro/pulls/807/
        // https://gitee.com/zhijiantianya/ruoyi-vue-pro/pulls/1432/
        path = HttpUtils.decodeUrlPath(path);

        // 打开文件流，边读边写；输出完成、失败或客户端中断时都会关闭文件流
        try (InputStream content = fileService.getFileStream(configId, path)) {
            if (content == null) {
                log.warn("[getFileContent][configId({}) path({}) 文件不存在]", configId, path);
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return;
            }
            FileDO file = fileService.getFileByConfigIdAndPath(configId, path);
            String filename = file != null && StrUtil.isNotEmpty(file.getName()) ? file.getName() : FileUtil.getName(path);
            writeAttachment(response, filename, content);
        }
    }

    /**
     * 获取文件分页。
     *
     * @param pageVO 管理端文件分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得文件分页")
    @PreAuthorize("@ss.hasPermission('infra:file:query')")
    public CommonResult<PageResult<FileRespVO>> getFilePage(@Valid FilePageReqVO pageVO) {
        PageResult<FileDO> pageResult = fileService.getFilePage(pageVO);
        return success(BeanUtils.toBean(pageResult, FileRespVO.class));
    }

}
