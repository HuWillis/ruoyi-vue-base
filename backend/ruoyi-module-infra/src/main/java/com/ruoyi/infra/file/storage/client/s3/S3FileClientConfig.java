package com.ruoyi.infra.file.storage.client.s3;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.infra.file.storage.client.FileClientConfig;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * S3 文件客户端的配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class S3FileClientConfig implements FileClientConfig {

    /**
     * 七牛云对象存储端点标识。
     *
     * @since 1.0.0
     */
    public static final String ENDPOINT_QINIU = "qiniucs.com";
    /**
     * 阿里云对象存储端点标识。
     *
     * @since 1.0.0
     */
    public static final String ENDPOINT_ALIYUN = "aliyuncs.com";
    /**
     * 腾讯云对象存储端点标识。
     *
     * @since 1.0.0
     */
    public static final String ENDPOINT_TENCENT = "myqcloud.com";
    /**
     * 火山云（字节）
     *
     * @since 1.0.0
     */
    public static final String ENDPOINT_VOLCES = "volces.com";

    /**
     * 节点地址。
     * <p>
     * 1. MinIO：<a href="https://www.iocoder.cn/Spring-Boot/MinIO">www.iocoder.cn</a> 。例如，{@code http://127.0.0.1:9000}
     * 2. 阿里云：<a href="https://help.aliyun.com/document_detail/31837.html">help.aliyun.com</a>
     * 3. 腾讯云：<a href="https://cloud.tencent.com/document/product/436/6224">cloud.tencent.com</a>
     * 4. 七牛云：<a href="https://developer.qiniu.com/kodo/4088/s3-access-domainname">developer.qiniu.com</a>
     * 5. 华为云：<a href="https://console.huaweicloud.com/apiexplorer/#/endpoint/OBS">console.huaweicloud.com</a>
     * 6. 火山云：<a href="https://www.volcengine.com/docs/6349/107356">www.volcengine.com</a>
     * 7. RustFS：<a href="https://docs.rustfs.com/en/administration/protocols/s3/">docs.rustfs.com</a> 。例如，{@code http://127.0.0.1:9000}（S3 API 端口，不是 9001 控制台端口）
     *
     * @since 1.0.0
     */
    @NotNull(message = "endpoint 不能为空")
    private String endpoint;
    /**
     * 自定义域名。
     * <p>
     * 1. MinIO：通过 Nginx 配置
     * 2. 阿里云：<a href="https://help.aliyun.com/document_detail/31836.html">help.aliyun.com</a>
     * 3. 腾讯云：<a href="https://cloud.tencent.com/document/product/436/11142">cloud.tencent.com</a>
     * 4. 七牛云：<a href="https://developer.qiniu.com/kodo/8556/set-the-custom-source-domain-name">developer.qiniu.com</a>
     * 5. 华为云：<a href="https://support.huaweicloud.com/usermanual-obs/obs_03_0032.html">support.huaweicloud.com</a>
     * 6. 火山云：<a href="https://www.volcengine.com/docs/6349/128983">www.volcengine.com</a>
     * 7. RustFS：不填写时为 endpoint/bucket；PathStyle 访问时需带上 /bucket，例如 {@code http://127.0.0.1:9000/ruoyi-vue-pro}，且需前端可访问
     *
     * @since 1.0.0
     */
    @URL(message = "domain 必须是 URL 格式")
    private String domain;
    /**
     * 存储 Bucket。
     *
     * @since 1.0.0
     */
    @NotNull(message = "bucket 不能为空")
    private String bucket;

    /**
     * 访问 Key。
     * <p>
     * 1. MinIO：<a href="https://www.iocoder.cn/Spring-Boot/MinIO">www.iocoder.cn</a>
     * 2. 阿里云：<a href="https://ram.console.aliyun.com/manage/ak">ram.console.aliyun.com</a>
     * 3. 腾讯云：<a href="https://console.cloud.tencent.com/cam/capi">console.cloud.tencent.com</a>
     * 4. 七牛云：<a href="https://portal.qiniu.com/user/key">portal.qiniu.com</a>
     * 5. 华为云：<a href="https://support.huaweicloud.com/qs-obs/obs_qs_0005.html">support.huaweicloud.com</a>
     * 6. 火山云：<a href="https://console.volcengine.com/iam/keymanage/">console.volcengine.com</a>
     * 7. RustFS：<a href="https://docs.rustfs.com/en/installation/container/docker/">docs.rustfs.com</a> 。例如，启动时配置的 RUSTFS_ACCESS_KEY
     *
     * @since 1.0.0
     */
    @NotNull(message = "accessKey 不能为空")
    private String accessKey;
    /**
     * 访问 Secret。
     *
     * @since 1.0.0
     */
    @NotNull(message = "accessSecret 不能为空")
    private String accessSecret;

    /**
     * 是否启用 PathStyle 访问。
     * <p>
     * MinIO、RustFS：建议 true。其中，RustFS 默认使用 PathStyle，虚拟主机风格需服务端额外配置 RUSTFS_SERVER_DOMAINS
     *
     * @since 1.0.0
     */
    @NotNull(message = "enablePathStyleAccess 不能为空")
    private Boolean enablePathStyleAccess;

    /**
     * 是否公开访问。
     * <p>
     * true：公开访问，所有人都可以访问
     * false：私有访问，只有配置的 accessKey 才可以访问
     *
     * @since 1.0.0
     */
    @NotNull(message = "是否公开访问不能为空")
    private Boolean enablePublicAccess;

    /**
     * 区域。
     * <p>
     * 1. AWS S3：<a href="https://docs.aws.amazon.com/general/latest/gr/s3.html">docs.aws.amazon.com</a> 例如，us-east-1、us-west-2
     * 2. MinIO：可以填任意值，通常使用 us-east-1
     * 3. 阿里云：不需要填写，会自动识别
     * 4. 腾讯云：不需要填写，会自动识别
     * 5. 七牛云：不需要填写，会自动识别
     * 6. 华为云：不需要填写，会自动识别
     * 7. 火山云：不需要填写，会自动识别
     * 8. RustFS：需与服务端的 RUSTFS_REGION 一致，默认 us-east-1；不填写时，也使用 us-east-1
     *
     * @since 1.0.0
     */
    private String region;

    /**
     * 校验域名格式。
     *
     * @return Domain有效时为 true，否则为 false
     * @since 1.0.0
     */
    @SuppressWarnings("RedundantIfStatement")
    @AssertTrue(message = "domain 不能为空")
    @JsonIgnore
    public boolean isDomainValid() {
        // 如果是七牛，必须带有 domain
        if (StrUtil.contains(endpoint, ENDPOINT_QINIU) && StrUtil.isEmpty(domain)) {
            return false;
        }
        return true;
    }

}
