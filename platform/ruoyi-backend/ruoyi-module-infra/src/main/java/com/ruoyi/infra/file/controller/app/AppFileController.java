package com.ruoyi.infra.file.controller.app;

import com.ruoyi.common.model.CommonResult;
import com.ruoyi.infra.file.model.vo.FileCreateReqVO;
import com.ruoyi.infra.file.model.vo.FilePresignedUrlRespVO;
import com.ruoyi.infra.file.model.vo.FileUploadReqVO;
import com.ruoyi.infra.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 应用端文件存储接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "用户 App - 文件存储")
@RestController("appFileController")
@RequestMapping("/infra/file")
@Validated
@Slf4j
public class AppFileController {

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
    @Operation(summary = "上传文件")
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

}
