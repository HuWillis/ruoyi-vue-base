package com.ruoyi.infra.file.storage.local;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.infra.file.storage.client.local.LocalFileClient;
import com.ruoyi.infra.file.storage.client.local.LocalFileClientConfig;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证 LocalFileClient 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LocalFileClientTest {

    /**
     * 测试文件所在的临时目录。
     *
     * @since 1.0.0
     */
    @TempDir
    public File tempDir;

    /**
     * 验证 upload 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpload_success() {
        LocalFileClient client = createClient();
        byte[] content = "test".getBytes(StandardCharsets.UTF_8);
        String path = "avatar/test.txt";

        String url = client.upload(content, path, "text/plain");

        assertEquals("http://127.0.0.1:48080/admin-api/infra/file/0/get/avatar/test.txt", url);
        assertArrayEquals(content, FileUtil.readBytes(new File(tempDir, path)));
        assertArrayEquals(content, client.getContent(path));

        client.delete(path);
        assertFalse(FileUtil.exist(new File(tempDir, path)));
    }

    /**
     * 核对 upload 在 encodeUrlPath 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpload_encodeUrlPath() {
        LocalFileClient client = createClient();
        byte[] content = "test".getBytes(StandardCharsets.UTF_8);
        String path = "avatar/中文 100%+文件.txt";

        String url = client.upload(content, path, "text/plain");

        assertEquals("http://127.0.0.1:48080/admin-api/infra/file/0/get/avatar/%E4%B8%AD%E6%96%87%20100%25+%E6%96%87%E4%BB%B6.txt", url);
        assertArrayEquals(content, FileUtil.readBytes(new File(tempDir, path)));
    }

    /**
     * 验证 upload 在流式传输时的结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testUpload_stream() throws Exception {
        // 准备参数：3MB 的文件流
        LocalFileClient client = createClient();
        byte[] content = new byte[3 * 1024 * 1024];
        Arrays.fill(content, (byte) 'a');
        String path = "avatar/大文件.txt";

        String url = client.upload(new ByteArrayInputStream(content), content.length, path, "text/plain");

        // 断言：边读边写到目标文件，打开的文件流读取到完整内容
        assertEquals("http://127.0.0.1:48080/admin-api/infra/file/0/get/avatar/%E5%A4%A7%E6%96%87%E4%BB%B6.txt", url);
        assertArrayEquals(content, FileUtil.readBytes(new File(tempDir, path)));
        try (InputStream input = client.getStream(path)) {
            assertArrayEquals(content, StreamUtils.copyToByteArray(input));
        }
    }

    /**
     * 验证 getStream 在异常分支抛出 ServiceException。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetStream_notExists() {
        LocalFileClient client = createClient();

        // 调用，并断言：文件不存在时返回 null，沿用 404 规则；路径越界仍拒绝
        assertNull(client.getStream("avatar/missing.txt"));
        assertThrows(ServiceException.class, () -> client.getStream("../test.txt"));
    }

    /**
     * 验证 upload 在异常分支抛出 ServiceException。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpload_pathInvalid() {
        LocalFileClient client = createClient();
        byte[] content = "test".getBytes(StandardCharsets.UTF_8);

        assertThrows(ServiceException.class, () -> client.upload(content, "../test.txt", "text/plain"));
        assertFalse(FileUtil.exist(new File(tempDir.getParentFile(), "test.txt")));
    }

    /**
     * 验证 LocalFileClient 的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    @Disabled
    public void test() {
        // 创建客户端
        LocalFileClientConfig config = new LocalFileClientConfig();
        config.setDomain("http://127.0.0.1:48080");
        config.setBasePath("/Users/yunai/file_test");
        LocalFileClient client = new LocalFileClient(0L, config);
        client.init();
        // 上传文件
        String path = IdUtil.fastSimpleUUID() + ".jpg";
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        String fullPath = client.upload(content, path, "image/jpeg");
        System.out.println("访问地址：" + fullPath);
        client.delete(path);
    }

    /**
     * 验证 getContent 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    @Disabled
    public void testGetContent_notFound() {
        // 创建客户端
        LocalFileClientConfig config = new LocalFileClientConfig();
        config.setDomain("http://127.0.0.1:48080");
        config.setBasePath("/Users/yunai/file_test");
        LocalFileClient client = new LocalFileClient(0L, config);
        client.init();
        // 上传文件
        byte[] content = client.getContent(randomString());
        System.out.println();
    }

    /**
     * 创建客户端。
     *
     * @return 本地文件客户端
     * @since 1.0.0
     */
    private LocalFileClient createClient() {
        LocalFileClientConfig config = new LocalFileClientConfig();
        config.setDomain("http://127.0.0.1:48080");
        config.setBasePath(tempDir.getAbsolutePath());
        LocalFileClient client = new LocalFileClient(0L, config);
        client.init();
        return client;
    }

}
