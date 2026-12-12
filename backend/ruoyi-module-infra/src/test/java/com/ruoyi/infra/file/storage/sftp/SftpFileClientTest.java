package com.ruoyi.infra.file.storage.sftp;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.IdUtil;
import com.ruoyi.infra.file.storage.client.sftp.SftpFileClient;
import com.ruoyi.infra.file.storage.client.sftp.SftpFileClientConfig;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import cn.hutool.extra.ssh.Sftp;
import cn.hutool.extra.ssh.JschRuntimeException;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * {@link SftpFileClient} 集成测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SftpFileClientTest {

//    docker run -p 2222:22 -d \
//            -v $(pwd)/sftp-data:/home/foo/upload \
//    atmoz/sftp \
//    foo:pass:1001

    /**
     * 验证 SftpFileClient 的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    @Disabled
    public void test() {
        // 创建客户端
        SftpFileClientConfig config = new SftpFileClientConfig();
        config.setDomain("http://127.0.0.1:48080");
        config.setBasePath("/upload"); // 注意，这个是相对路径，不是实际 linux 上的路径！！！
        config.setHost("127.0.0.1");
        config.setPort(2222);
        config.setUsername("foo");
        config.setPassword(System.getenv("FILE_TEST_PASSWORD"));
        SftpFileClient client = new SftpFileClient(0L, config);
        client.init();
        // 上传文件
        String path = IdUtil.fastSimpleUUID() + ".jpg";
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        String fullPath = client.upload(content, path, "image/jpeg");
        System.out.println("访问地址：" + fullPath);
        if (false) {
            byte[] bytes = client.getContent(path);
            System.out.println("文件内容：" + bytes);
        }
        if (false) {
            client.delete(path);
        }
    }

    /**
     * 验证 getContent 在流式传输时的结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetContent_stream() {
        Sftp sftp = mock(Sftp.class);
        SftpFileClient client = buildMockClient(sftp);
        byte[] content = "synthetic-sftp-content".getBytes(StandardCharsets.UTF_8);
        // mock 下载方法
        doAnswer(invocation -> {
            invocation.<OutputStream>getArgument(1).write(content);
            return null;
        }).when(sftp).download(eq("/upload/test.txt"), any(OutputStream.class));

        byte[] result = client.getContent("test.txt");

        assertArrayEquals(content, result);
        verify(sftp).reconnectIfTimeout();
        verify(sftp).download(eq("/upload/test.txt"), any(OutputStream.class));
        verifyNoMoreInteractions(sftp);
    }

    /**
     * 验证 getContent 在异常分支抛出 JschRuntimeException。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetContent_downloadFailure() {
        Sftp sftp = mock(Sftp.class);
        SftpFileClient client = buildMockClient(sftp);
        JschRuntimeException failure = new JschRuntimeException("synthetic failure");
        // mock 下载失败
        doThrow(failure).when(sftp).download(eq("/upload/test.txt"), any(OutputStream.class));

        JschRuntimeException result = assertThrows(JschRuntimeException.class, () -> client.getContent("test.txt"));

        assertSame(failure, result);
        verify(sftp).reconnectIfTimeout();
        verify(sftp).download(eq("/upload/test.txt"), any(OutputStream.class));
        verifyNoMoreInteractions(sftp);
    }

    /**
     * 验证 upload 在流式传输时的结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpload_stream() {
        Sftp sftp = mock(Sftp.class);
        SftpFileClient client = buildMockClient(sftp);
        byte[] content = "synthetic-upload-content".getBytes(StandardCharsets.UTF_8);
        // mock 上传方法
        when(sftp.upload(eq("/upload/"), eq("test.txt"), any(InputStream.class))).thenAnswer(invocation -> {
            assertArrayEquals(content, invocation.<InputStream>getArgument(2).readAllBytes());
            return true;
        });

        String result = client.upload(content, "test.txt", "text/plain");

        assertEquals("http://localhost/admin-api/infra/file/0/get/test.txt", result);
        verify(sftp).reconnectIfTimeout();
        verify(sftp).mkDirs("/upload/");
        verify(sftp).upload(eq("/upload/"), eq("test.txt"), any(InputStream.class));
        verifyNoMoreInteractions(sftp);
    }

    /**
     * 核对 upload 在 nestedPath 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpload_nestedPath() {
        // 准备参数：默认会生成「日期目录/文件名」这种带子目录的 path
        Sftp sftp = mock(Sftp.class);
        SftpFileClient client = buildMockClient(sftp);
        byte[] content = "synthetic-upload-content".getBytes(StandardCharsets.UTF_8);
        // mock 上传方法
        when(sftp.upload(eq("/upload/20260101/"), eq("test.txt"), any(InputStream.class))).thenReturn(true);

        String result = client.upload(content, "20260101/test.txt", "text/plain");

        // 断言：远程路径只能使用 /，与服务端运行的操作系统无关
        assertEquals("http://localhost/admin-api/infra/file/0/get/20260101/test.txt", result);
        verify(sftp).reconnectIfTimeout();
        verify(sftp).mkDirs("/upload/20260101/");
        verify(sftp).upload(eq("/upload/20260101/"), eq("test.txt"), any(InputStream.class));
        verifyNoMoreInteractions(sftp);
    }

    /**
     * 验证 upload 在异常分支抛出 JschRuntimeException。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpload_failure() {
        Sftp sftp = mock(Sftp.class);
        SftpFileClient client = buildMockClient(sftp);
        // mock 上传失败
        when(sftp.upload(eq("/upload/"), eq("test.txt"), any(InputStream.class))).thenReturn(false);

        assertThrows(JschRuntimeException.class,
                () -> client.upload(new byte[0], "test.txt", "text/plain"));

        verify(sftp).reconnectIfTimeout();
        verify(sftp).mkDirs("/upload/");
        verify(sftp).upload(eq("/upload/"), eq("test.txt"), any(InputStream.class));
        verifyNoMoreInteractions(sftp);
    }

    /**
     * 构建模拟客户端。
     *
     * @param sftp SFTP客户端
     * @return 模拟客户端
     * @since 1.0.0
     */
    private SftpFileClient buildMockClient(Sftp sftp) {
        SftpFileClientConfig config = new SftpFileClientConfig();
        config.setBasePath("/upload");
        config.setDomain("http://localhost");
        SftpFileClient client = new SftpFileClient(0L, config);
        ReflectionTestUtils.setField(client, "sftp", sftp);
        return client;
    }

}
