package com.ruoyi.infra.file.model.vo;

import com.ruoyi.infra.file.storage.utils.FilePathUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传文件 请求参数。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "上传文件 Request VO")
@Data
public class FileUploadReqVO {

    /**
     * 文件。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件附件", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "文件附件不能为空")
    private MultipartFile file;

    /**
     * 文件目录。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件目录", example = "XXX/YYY")
    private String directory;

    /**
     * 判断目录是否有效。
     *
     * @return 目录有效时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "文件目录不正确")
    @JsonIgnore
    public boolean isDirectoryValid() {
        return isDirectoryValid(directory);
    }

    /**
     * 判断目录是否有效。
     *
     * @param directory 目录
     * @return 目录有效时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isDirectoryValid(String directory) {
        return FilePathUtils.isDirectoryValid(directory);
    }

}
