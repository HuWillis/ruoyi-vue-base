package com.ruoyi.infra.file.service;

import com.google.common.collect.ImmutableList;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import cn.hutool.core.io.resource.ResourceUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.ObjectUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.framework.test.core.util.AssertUtils;
import com.ruoyi.infra.file.model.vo.FileCreateReqVO;
import com.ruoyi.infra.file.model.vo.FilePageReqVO;
import com.ruoyi.infra.file.model.vo.FilePresignedUrlRespVO;
import com.ruoyi.infra.file.model.entity.FileDO;
import com.ruoyi.infra.file.mapper.FileMapper;
import com.ruoyi.infra.file.storage.client.FileClient;
import jakarta.annotation.Resource;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.lang.NonNull;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StreamUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证 FileServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({FileServiceImpl.class, FileReferenceService.class})
public class FileServiceImplTest extends BaseDbUnitTest {

    /**
     * 文件服务。
     *
     * @since 1.0.0
     */
    @Resource
    private FileServiceImpl fileService;

    /**
     * 文件操作数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private FileMapper fileMapper;

    /**
     * 模拟文件配置服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private FileConfigService fileConfigService;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_AS_DIRECTORY = true;
    }

    /**
     * 逐项核对 getFilePage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetFilePage() {
        FileDO dbFile = randomPojo(FileDO.class, o -> { // 等会查询到
            o.setPath("yunai");
            o.setType("image/jpg");
            o.setCreateTime(buildTime(2021, 1, 15));
        });
        fileMapper.insert(dbFile);
        // 测试 path 不匹配
        fileMapper.insert(ObjectUtils.cloneIgnoreId(dbFile, o -> o.setPath("tudou")));
        // 测试 type 不匹配
        fileMapper.insert(ObjectUtils.cloneIgnoreId(dbFile, o -> {
            o.setType("image/png");
        }));
        // 测试 createTime 不匹配
        fileMapper.insert(ObjectUtils.cloneIgnoreId(dbFile, o -> {
            o.setCreateTime(buildTime(2020, 1, 15));
        }));
        FilePageReqVO reqVO = new FilePageReqVO();
        reqVO.setPath("yunai");
        reqVO.setType("jp");
        reqVO.setCreateTime((new LocalDateTime[]{buildTime(2021, 1, 10), buildTime(2021, 1, 20)}));

        PageResult<FileDO> pageResult = fileService.getFilePage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        AssertUtils.assertPojoEquals(dbFile, pageResult.getList().get(0));
    }

    /**
     * content、name、directory、type 都非空。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_01() throws Exception {
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        String name = "单测文件名";
        String directory = randomString();
        String type = "image/jpeg";
        // mock Master 文件客户端
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        String url = randomString();
        AtomicReference<String> pathRef = new AtomicReference<>();
        when(client.upload(same(content), argThat(path -> {
            assertTrue(path.matches(directory + "/\\d{8}/\\d+/" + name + ".jpg"));
            pathRef.set(path);
            return true;
        }), eq(type))).thenReturn(url);
        when(client.getId()).thenReturn(10L);
        String result = fileService.createFile(content, name, directory, type);
        assertEquals(result, url);
        // 校验数据
        FileDO file = fileMapper.selectOne(FileDO::getUrl, url);
        assertEquals(10L, file.getConfigId());
        assertEquals(pathRef.get(), file.getPath());
        assertEquals(url, file.getUrl());
        assertEquals(type, file.getType());
        assertEquals(content.length, file.getSize());
    }

    /**
     * content 非空，其它都空。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_02() throws Exception {
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        // mock Master 文件客户端
        String type = "image/jpeg";
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        String url = randomString();
        AtomicReference<String> pathRef = new AtomicReference<>();
        when(client.upload(same(content), argThat(path -> {
            assertTrue(path.matches("\\d{8}/\\d+/6318848e882d8a7e7e82789d87608f684ee52d41966bfc8cad3ce15aad2b970e\\.jpg"));
            pathRef.set(path);
            return true;
        }), eq(type))).thenReturn(url);
        when(client.getId()).thenReturn(10L);
        String result = fileService.createFile(content, null, null, null);
        assertEquals(result, url);
        // 校验数据
        FileDO file = fileMapper.selectOne(FileDO::getUrl, url);
        assertEquals(10L, file.getConfigId());
        assertEquals(pathRef.get(), file.getPath());
        assertEquals(url, file.getUrl());
        assertEquals(type, file.getType());
        assertEquals(content.length, file.getSize());
    }

    /**
     * 验证 createFile 在 success_image 场景下的成立条件。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_image() throws Exception {
        for (String extension : new String[]{"jpg", "png", "gif", "bmp"}) {
            String type = "jpg".equals(extension) ? "image/jpeg" : "image/" + extension;
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            assertTrue(ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB), extension, outputStream));
            byte[] content = outputStream.toByteArray();
            String name = "头像." + extension.toUpperCase(Locale.ROOT);
            FileClient client = mock(FileClient.class);
            when(fileConfigService.getMasterFileClient()).thenReturn(client);
            String url = randomString();
            when(client.upload(same(content), anyString(), eq(type))).thenReturn(url);

            String result = fileService.createFile(content, name, null, "application/octet-stream");
            assertEquals(url, result);
            FileDO file = fileMapper.selectOne(FileDO::getUrl, url);
            assertEquals(name, file.getName());
            assertEquals(type, file.getType());
        }
    }

    /**
     * 核对 createFile 在 success_excel 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_excel() throws Exception {
        for (String extension : new String[]{"xls", "xlsx"}) {
            String type = "xls".equals(extension) ? "application/vnd.ms-excel"
                    : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            byte[] content;
            try (Workbook workbook = "xls".equals(extension) ? new HSSFWorkbook() : new XSSFWorkbook();
                 ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                workbook.createSheet("用户").createRow(0).createCell(0).setCellValue("芋道源码");
                workbook.write(outputStream);
                content = outputStream.toByteArray();
            }
            FileClient client = mock(FileClient.class);
            when(fileConfigService.getMasterFileClient()).thenReturn(client);
            String url = randomString();
            when(client.upload(same(content), anyString(), eq(type))).thenReturn(url);

            String result = fileService.createFile(content, "用户." + extension, null, null);
            assertEquals(url, result);
            assertEquals(type, fileMapper.selectOne(FileDO::getUrl, url).getType());
        }
    }

    /**
     * 核对 createFile 在 success_detectType 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_detectType() throws Exception {
        for (String declaredType : new String[]{null, "", "image/jpg", "text/html", "application/octet-stream"}) {
            byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
            FileClient client = mock(FileClient.class);
            when(fileConfigService.getMasterFileClient()).thenReturn(client);
            String url = randomString();
            when(client.upload(same(content), anyString(), eq("image/jpeg"))).thenReturn(url);

            String result = fileService.createFile(content, "头像.jpg", null, declaredType);
            assertEquals(url, result);
            assertEquals("image/jpeg", fileMapper.selectOne(FileDO::getUrl, url).getType());
        }
    }

    /**
     * 核对 createFile 在 success_document 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_document() throws Exception {
        for (String[] document : new String[][]{
                {"test.svg", "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>", "image/svg+xml"},
                {"test.html", "<html><script>alert(1)</script></html>", "text/html"},
                {"test.xml", "<?xml version=\"1.0\"?><root>test</root>", "application/xml"},
                {"test.markdown", "# test\n\nhello", "text/markdown"},
                {"test.eml", "From: a@example.com\r\nTo: b@example.com\r\nSubject: test\r\n\r\nhello", "message/rfc822"}}) {
            String name = document[0];
            byte[] content = document[1].getBytes(StandardCharsets.UTF_8);
            String type = document[2];
            FileClient client = mock(FileClient.class);
            when(fileConfigService.getMasterFileClient()).thenReturn(client);
            String url = randomString();
            when(client.upload(same(content), anyString(), eq(type))).thenReturn(url);

            String result = fileService.createFile(content, name, null, "application/octet-stream");
            assertEquals(url, result);
            assertEquals(type, fileMapper.selectOne(FileDO::getUrl, url).getType());
        }
    }

    /**
     * 核对 createFile 在 success_fakeExtensionDetectContent 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_fakeExtensionDetectContent() throws Exception {
        for (String name : new String[]{"图标.xml", "图标.txt"}) {
            // 准备参数：SVG 内容伪装成其他扩展名
            byte[] content = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>"
                    .getBytes(StandardCharsets.UTF_8);
            FileClient client = mock(FileClient.class);
            when(fileConfigService.getMasterFileClient()).thenReturn(client);
            String url = randomString();
            when(client.upload(same(content), anyString(), eq("image/svg+xml"))).thenReturn(url);

            String result = fileService.createFile(content, name, null, "text/plain");
            // 断言：以内容识别的类型上传，文件存储器据此按附件下载
            assertEquals(url, result);
            FileDO file = fileMapper.selectOne(FileDO::getUrl, url);
            assertEquals(name, file.getName());
            assertEquals("image/svg+xml", file.getType());
        }
    }

    /**
     * 核对 createFile 在 success_opus 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_opus() throws Exception {
        byte[] content = new byte[64];
        System.arraycopy("OggS".getBytes(StandardCharsets.US_ASCII), 0, content, 0, 4);
        System.arraycopy("OpusHead".getBytes(StandardCharsets.US_ASCII), 0, content, 28, 8);
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        String url = randomString();
        when(client.upload(same(content), anyString(), eq("audio/opus"))).thenReturn(url);

        String result = fileService.createFile(content, "voice.ogg", null, "audio/ogg;codecs=opus");
        assertEquals(url, result);
        assertEquals("audio/opus", fileMapper.selectOne(FileDO::getUrl, url).getType());
    }

    /**
     * 核对 createFile 在 typeNotAllowed_fakeImage 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_typeNotAllowed_fakeImage() {
        for (String text : new String[]{"<html><script>alert(1)</script></html>",
                "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>", "普通文本"}) {
            byte[] content = text.getBytes(StandardCharsets.UTF_8);

            assertServiceException(() -> fileService.createFile(content, "头像.jpg", null, "image/jpeg"),
                    FILE_TYPE_NOT_ALLOWED);
            // 断言未上传文件、未保存记录
            verifyNoInteractions(fileConfigService);
            assertEquals(0L, fileMapper.selectCount());
        }
    }

    /**
     * 验证 createFile 在 typeNotAllowed_extension 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_typeNotAllowed_extension() {
        for (String name : new String[]{"头像.svg", "头像.js", "头像.exe", "头像.unknown", "头像.png"}) {
            byte[] content = ResourceUtil.readBytes("file/erweima.jpg");

            assertServiceException(() -> fileService.createFile(content, name, null, "image/jpeg"), FILE_TYPE_NOT_ALLOWED);
            verifyNoInteractions(fileConfigService);
        }
    }

    /**
     * 核对 createFile 在 success_bin 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_success_bin() throws Exception {
        for (String name : new String[]{"固件.bin", "FIRMWARE.BIN", "firmware.Bin"}) {
            // 准备参数：IoT OTA 固件，Tika 无法识别的二进制内容
            byte[] content = buildFirmwareContent();
            FileClient client = mock(FileClient.class);
            when(fileConfigService.getMasterFileClient()).thenReturn(client);
            String url = randomString();
            when(client.upload(same(content), anyString(), eq("application/octet-stream"))).thenReturn(url);

            // 调用：不信任客户端传入的 type
            String result = fileService.createFile(content, name, "iot/ota", "image/png");
            assertEquals(url, result);
            FileDO file = fileMapper.selectOne(FileDO::getUrl, url);
            assertEquals(name, file.getName());
            assertEquals("application/octet-stream", file.getType());
            assertEquals(content.length, file.getSize());
        }
    }

    /**
     * 核对 createFile 在 typeNotAllowed_binContent 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_typeNotAllowed_binContent() {
        byte[] elf = buildFirmwareContent();
        System.arraycopy(new byte[]{0x7F, 'E', 'L', 'F', 2, 1, 1}, 0, elf, 0, 7);
        elf[16] = 2; // e_type = ET_EXEC
        byte[] exe = buildFirmwareContent();
        exe[0] = 'M';
        exe[1] = 'Z';
        for (byte[] content : new byte[][]{elf, exe,
                "#!/bin/sh\nrm -rf /tmp/test\n".getBytes(StandardCharsets.UTF_8),
                "<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8),
                "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8),
                ResourceUtil.readBytes("file/erweima.jpg")}) {
            // 调用，并断言异常：.bin 的内容，必须是无法识别为其他类型的二进制
            assertServiceException(() -> fileService.createFile(content, "固件.bin", null, "application/octet-stream"),
                    FILE_TYPE_NOT_ALLOWED);
            // 断言未上传文件、未保存记录
            verifyNoInteractions(fileConfigService);
            assertEquals(0L, fileMapper.selectCount());
        }
    }

    /**
     * 核对 createFile 在 typeNotAllowed_binaryOtherExtension 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_typeNotAllowed_binaryOtherExtension() {
        for (String name : new String[]{"固件.so", "固件.dump", "固件.unknown", "固件"}) {
            // 准备参数：同样识别为 application/octet-stream 的其它后缀，不放行
            byte[] content = buildFirmwareContent();

            assertServiceException(() -> fileService.createFile(content, name, null, "application/octet-stream"),
                    FILE_TYPE_NOT_ALLOWED);
            // 断言未上传文件、未保存记录
            verifyNoInteractions(fileConfigService);
            assertEquals(0L, fileMapper.selectCount());
        }
    }

    /**
     * 构造固件内容：类似 ARM Cortex-M 的向量表开头，包含 0x00 等不可打印字节，Tika 无法识别。
     *
     * @return 用于验证文件读写的原始字节数组
     * @since 1.0.0
     */
    private static byte[] buildFirmwareContent() {
        byte[] content = new byte[256];
        byte[] header = new byte[]{0x00, 0x50, 0x00, 0x20, (byte) 0xC1, 0x01, 0x00, 0x08,
                (byte) 0xC9, 0x01, 0x00, 0x08, (byte) 0xCB, 0x01, 0x00, 0x08};
        System.arraycopy(header, 0, content, 0, header.length);
        for (int i = header.length; i < content.length; i++) {
            content[i] = (byte) (i * 7);
        }
        return content;
    }

    /**
     * 验证 createFile 在 fileIsEmpty 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFile_fileIsEmpty() {
        byte[] content = new byte[0];

        assertServiceException(() -> fileService.createFile(content, "头像.jpg", null, null), FILE_IS_EMPTY);
        verifyNoInteractions(fileConfigService);
    }

    /**
     * 验证 presignPutUrl 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testPresignPutUrl_success() {
        for (String extension : new String[]{"jpg", "JPEG", "jfif", "png", "gif", "webp", "bmp", "ico", "tiff",
                "avif", "heic", "heif", "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv", "md",
                "zip", "rar", "mp3", "mp4", "svg", "html", "htm", "xml", "markdown", "eml", "msg", "epub",
                "json", "opus", "ogg", "m4a", "webm", "amr", "wma", "wmv", "flv", "mkv", "bin", "BIN"}) {
            String name = "测试文件." + extension;
            FileClient client = mock(FileClient.class);
            when(fileConfigService.getMasterFileClient()).thenReturn(client);
            when(client.getId()).thenReturn(10L);
            when(client.presignPutUrl(anyString())).thenReturn("upload-url");
            when(client.presignGetUrl(anyString(), isNull())).thenReturn("visit-url");

            FilePresignedUrlRespVO result = fileService.presignPutUrl(name, "avatar");
            assertEquals(10L, result.getConfigId());
            assertTrue(result.getPath().endsWith("/" + name));
            assertEquals("upload-url", result.getUploadUrl());
            assertEquals("visit-url", result.getUrl());
        }
    }

    /**
     * 不支持预签名的存储应返回可识别的业务错误。
     *
     * @since 1.0.0
     */
    @Test
    public void testPresignPutUrl_unsupportedStorage() {
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        when(client.presignPutUrl(anyString())).thenThrow(new UnsupportedOperationException());

        assertServiceException(() -> fileService.presignPutUrl("测试文件.txt", null), FILE_DIRECT_UPLOAD_UNSUPPORTED);
    }

    /**
     * 验证 presignPutUrl 在 typeNotAllowed 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testPresignPutUrl_typeNotAllowed() {
        for (String name : new String[]{"test.php", "test.jsp", "test.js", "test.exe", "test.unknown", "test",
                "test.so", "test.dump", "test.sh", "test.bin.exe"}) {
            assertServiceException(() -> fileService.presignPutUrl(name, null), FILE_TYPE_NOT_ALLOWED);
            verifyNoInteractions(fileConfigService);
        }
    }

    /**
     * 核对 presignGetUrlList 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testPresignGetUrlList() {
        String first = "https://example.com/docs/a,b.jpg";
        String second = "https://example.com/docs/c.png";
        List<String> urls = ImmutableList.of(first, second, first);
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        when(client.presignGetUrl(first, 300)).thenReturn("signed-first");
        when(client.presignGetUrl(second, 300)).thenReturn("signed-second");

        List<String> result = fileService.presignGetUrlList(urls, 300);
        assertEquals(ImmutableList.of("signed-first", "signed-second", "signed-first"), result);
        verify(fileConfigService).getMasterFileClient();
    }

    /**
     * 验证 deleteFile 正常输入时的处理结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testDeleteFile_success() throws Exception {
        FileDO dbFile = randomPojo(FileDO.class, o -> o.setConfigId(10L).setPath("tudou.jpg"));
        fileMapper.insert(dbFile);// @Sql: 先插入出一条存在的数据
        // mock Master 文件客户端
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getFileClient(eq(10L))).thenReturn(client);
        Long id = dbFile.getFileId();

        FileDO reference = randomPojo(FileDO.class, o -> o.setConfigId(10L).setPath("tudou.jpg"));
        fileMapper.insert(reference);
        fileService.deleteFile(id);
        assertNull(fileMapper.selectById(id));
        verify(client, never()).delete("tudou.jpg");
        assertNotNull(fileMapper.selectById(reference.getFileId()));
        fileService.deleteFileList(Collections.singletonList(reference.getFileId()));
        verify(client).delete(eq("tudou.jpg"));
    }

    /**
     * 批量删除的每次物理删除均受事务保护。存储失败后保留引用供重试。
     *
     * @throws Exception 文件客户端调用失败
     * @since 1.0.0
     */
    @Test
    void keepReferenceOnStorageFailure() throws Exception {
        FileDO file = randomPojo(FileDO.class, row -> row.setConfigId(10L).setPath("document.pdf"));
        fileMapper.insert(file);
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getFileClient(10L)).thenReturn(client);
        doAnswer(invocation -> {
            assertTrue(TransactionSynchronizationManager.isActualTransactionActive());
            throw new IOException("存储暂时不可用");
        }).when(client).delete("document.pdf");

        assertThrows(IOException.class,
                () -> fileService.deleteFileList(Collections.singletonList(file.getFileId())));
        assertNotNull(fileMapper.selectById(file.getFileId()));
        doNothing().when(client).delete("document.pdf");
        fileService.deleteFile(file.getFileId());
        assertNull(fileMapper.selectById(file.getFileId()));
    }

    /**
     * 验证 deleteFile 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteFile_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> fileService.deleteFile(id), FILE_NOT_EXISTS);
    }

    /**
     * 验证 deleteFile 在 pathInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteFile_pathInvalid() {
        FileDO dbFile = randomPojo(FileDO.class, o -> o.setConfigId(10L).setPath("../tudou.jpg"));
        fileMapper.insert(dbFile);

        assertServiceException(() -> fileService.deleteFile(dbFile.getFileId()), FILE_PATH_INVALID);
    }

    /**
     * 验证 getFileContent 的处理行为。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testGetFileContent() throws Exception {
        Long configId = 10L;
        String path = "tudou.jpg";
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getFileClient(eq(10L))).thenReturn(client);
        byte[] content = new byte[]{};
        when(client.getContent(eq("tudou.jpg"))).thenReturn(content);

        byte[] result = fileService.getFileContent(configId, path);
        assertSame(result, content);
    }

    /**
     * 验证 getFileContent 在 pathInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetFileContent_pathInvalid() {
        Long configId = 10L;
        String path = "../tudou.jpg";

        assertServiceException(() -> fileService.getFileContent(configId, path), FILE_PATH_INVALID);
    }

    /**
     * 逐项核对 getFileByConfigIdAndPath 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetFileByConfigIdAndPath() {
        FileDO dbFile = randomPojo(FileDO.class, o -> o.setConfigId(10L).setPath("avatar/中文 100%+文件.jpg"));
        fileMapper.insert(dbFile);
        FileDO latestFile = ObjectUtils.cloneIgnoreId(dbFile, o -> o.setName("最新文件名.jpg"));
        fileMapper.insert(latestFile);
        fileMapper.insert(ObjectUtils.cloneIgnoreId(dbFile, o -> o.setPath("avatar/other.jpg")));
        fileMapper.insert(ObjectUtils.cloneIgnoreId(dbFile, o -> o.setConfigId(20L)));

        FileDO result = fileService.getFileByConfigIdAndPath(10L, "avatar/中文 100%+文件.jpg");

        AssertUtils.assertPojoEquals(latestFile, result);
    }

    /**
     * 验证 createFile 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileByPresignedPath_success() {
        FileCreateReqVO reqVO = randomPojo(FileCreateReqVO.class, o -> {
            o.setPath("avatar/test.jpg");
            o.setName("test.jpg");
            o.setUrl("https://www.iocoder.cn/test.jpg?token=123");
        });

        Long fileId = fileService.createFile(reqVO);

        FileDO file = fileMapper.selectById(fileId);
        assertEquals("avatar/test.jpg", file.getPath());
        assertEquals("test.jpg", file.getName());
        assertEquals("https://www.iocoder.cn/test.jpg", file.getUrl());
        assertEquals("image/jpeg", file.getType());
    }

    /**
     * 核对 createFile 在 typeNotAllowed 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileByPresignedPath_typeNotAllowed() {
        for (String[] file : new String[][]{{"test.js", "avatar/test.js"}, {"test.jpg", "avatar/test.html"},
                {"test.html", "avatar/test.jpg"}, {"test.jpg", "avatar/test.png"}}) {
            String name = file[0];
            String path = file[1];
            FileCreateReqVO reqVO = randomPojo(FileCreateReqVO.class, o -> {
                o.setName(name);
                o.setPath(path);
                o.setType("image/jpeg");
            });

            assertServiceException(() -> fileService.createFile(reqVO), FILE_TYPE_NOT_ALLOWED);
            // 断言未保存记录
            assertEquals(0L, fileMapper.selectCount());
        }
    }

    /**
     * 核对 createFile 在 success_bin 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileByPresignedPath_success_bin() {
        // 准备参数：IoT OTA 固件，后缀大小写不敏感
        FileCreateReqVO reqVO = randomPojo(FileCreateReqVO.class, o -> {
            o.setPath("iot/ota/firmware.bin");
            o.setName("FIRMWARE.BIN");
            o.setUrl("https://www.iocoder.cn/iot/ota/firmware.bin");
            o.setType("text/html"); // 不信任客户端传入的 type
        });

        Long fileId = fileService.createFile(reqVO);

        FileDO file = fileMapper.selectById(fileId);
        assertEquals("iot/ota/firmware.bin", file.getPath());
        assertEquals("FIRMWARE.BIN", file.getName());
        assertEquals("application/octet-stream", file.getType());
    }

    /**
     * 核对 createFile 在 typeNotAllowed_bin 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileByPresignedPath_typeNotAllowed_bin() {
        for (String[] file : new String[][]{{"firmware.bin", "iot/firmware.exe"}, {"firmware.bin", "iot/firmware.so"},
                {"firmware.so", "iot/firmware.so"}, {"firmware.exe", "iot/firmware.bin"},
                {"firmware.bin", "iot/firmware.html"}, {"firmware", "iot/firmware.bin"}}) {
            String name = file[0];
            String path = file[1];
            FileCreateReqVO reqVO = randomPojo(FileCreateReqVO.class, o -> {
                o.setName(name);
                o.setPath(path);
                o.setType("application/octet-stream");
            });

            assertServiceException(() -> fileService.createFile(reqVO), FILE_TYPE_NOT_ALLOWED);
            // 断言未保存记录
            assertEquals(0L, fileMapper.selectCount());
        }
    }

    /**
     * 验证 createFile 在 nameInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileByPresignedPath_nameInvalid() {
        FileCreateReqVO reqVO = randomPojo(FileCreateReqVO.class, o -> {
            o.setPath("avatar/test.jpg");
            o.setName("../test.jpg");
        });

        assertServiceException(() -> fileService.createFile(reqVO), FILE_PATH_INVALID);
    }

    /**
     * 验证 createFile 在 pathInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileByPresignedPath_pathInvalid() {
        FileCreateReqVO reqVO = randomPojo(FileCreateReqVO.class, o -> {
            o.setPath("../test.jpg");
            o.setName("test.jpg");
        });

        assertServiceException(() -> fileService.createFile(reqVO), FILE_PATH_INVALID);
    }

    /** 同一文件连续上传必须隔离，登记失败只回收本次对象。 */
    @Test
    void compensateFailedUpload() throws Exception {
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        when(client.getId()).thenReturn(10L);
        when(client.upload(same(content), anyString(), eq("image/jpeg")))
                .thenAnswer(call -> "https://example.test/" + call.getArgument(1));
        String first = fileService.createFile(content, "same.jpg", "avatar", "image/jpeg");
        String next = fileService.createFile(content, "same.jpg", "avatar", "image/jpeg");
        assertNotEquals(first, next);

        // 让实际数据库的 URL 长度约束拒绝登记，验证补偿路径。
        AtomicReference<String> failedPath = new AtomicReference<>();
        when(client.upload(same(content), anyString(), eq("image/jpeg"))).thenAnswer(call -> {
            failedPath.set(call.getArgument(1));
            return "https://example.test/" + String.join("", Collections.nCopies(8192, "x"));
        });
        assertThrows(org.springframework.dao.DataAccessException.class,
                () -> fileService.createFile(content, "same.jpg", "avatar", "image/jpeg"));
        verify(client).delete(failedPath.get());
        assertEquals(2, fileMapper.selectCount());
    }

    /**
     * 验证 generateUploadPath 在 AllEnabled 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_AllEnabled() {
        String name = "test.jpg";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/yyyyMMdd/{雪花编号}/test.jpg
        assertTrue(path.startsWith(directory + "/"));
        // 包含日期格式：8 位数字，如 20240517
        assertTrue(path.matches(directory + "/\\d{8}/\\d+/test\\.jpg"));
    }

    /**
     * 验证 generateUploadPath 在 PrefixEnabled_SuffixDisabled 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_PrefixEnabled_SuffixDisabled() {
        String name = "test.jpg";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = false;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/yyyyMMdd/test.jpg
        assertTrue(path.startsWith(directory + "/"));
        // 包含日期格式：8 位数字，如 20240517
        assertTrue(path.matches(directory + "/\\d{8}/test\\.jpg"));
    }

    /**
     * 验证 generateUploadPath 在 PrefixDisabled_SuffixEnabled 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_PrefixDisabled_SuffixEnabled() {
        String name = "test.jpg";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = false;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/{雪花编号}/test.jpg
        assertTrue(path.startsWith(directory + "/"));
        assertTrue(path.matches(directory + "/\\d+/test\\.jpg"));
    }

    /**
     * 核对 generateUploadPath 在 AllDisabled 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_AllDisabled() {
        String name = "test.jpg";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = false;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = false;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/test.jpg
        assertEquals(directory + "/" + name, path);
    }

    /**
     * 验证 generateUploadPath 在 NoExtension 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_NoExtension() {
        String name = "test";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/yyyyMMdd/{雪花编号}/test
        assertTrue(path.startsWith(directory + "/"));
        assertTrue(path.matches(directory + "/\\d{8}/\\d+/test"));
    }

    /**
     * 验证 generateUploadPath 在 DirectoryNull 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_DirectoryNull() {
        String name = "test.jpg";
        String directory = null;
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：yyyyMMdd/{雪花编号}/test.jpg
        assertTrue(path.matches("\\d{8}/\\d+/test\\.jpg"));
    }

    /**
     * 验证 generateUploadPath 在 SuffixAsName_AllEnabled 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_SuffixAsName_AllEnabled() {
        String name = "test.jpg";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_AS_DIRECTORY = false;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/yyyyMMdd/test_{雪花编号}.jpg
        assertTrue(path.matches(directory + "/\\d{8}/test_\\d+\\.jpg"));
    }

    /**
     * 验证 generateUploadPath 在 SuffixAsName_PrefixDisabled 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_SuffixAsName_PrefixDisabled() {
        String name = "test.jpg";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = false;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_AS_DIRECTORY = false;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/test_{雪花编号}.jpg
        assertTrue(path.matches(directory + "/test_\\d+\\.jpg"));
    }

    /**
     * 验证 generateUploadPath 在 SuffixAsName_NoExtension 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_SuffixAsName_NoExtension() {
        String name = "test";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_AS_DIRECTORY = false;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：avatar/yyyyMMdd/test_{雪花编号}
        assertTrue(path.matches(directory + "/\\d{8}/test_\\d+"));
    }

    /**
     * 验证 generateUploadPath 在 FileNameInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_FileNameInvalid() {
        String name = "../test.jpg";
        String directory = "avatar";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = false;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = false;

        assertServiceException(() -> fileService.generateUploadPath(name, directory), FILE_PATH_INVALID);
    }

    /**
     * 验证 generateUploadPath 在 DirectoryInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_DirectoryInvalid() {
        String name = "test.jpg";
        String directory = "../avatar";

        assertServiceException(() -> fileService.generateUploadPath(name, directory), FILE_PATH_INVALID);
    }

    /**
     * 验证 generateUploadPath 在 DirectoryEmpty 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerateUploadPath_DirectoryEmpty() {
        String name = "test.jpg";
        String directory = "";
        FileServiceImpl.PATH_PREFIX_DATE_ENABLE = true;
        FileServiceImpl.PATH_SUFFIX_TIMESTAMP_ENABLE = true;

        String path = fileService.generateUploadPath(name, directory);

        // 格式为：yyyyMMdd/{雪花编号}/test.jpg
        assertTrue(path.matches("\\d{8}/\\d+/test\\.jpg"));
    }

    /**
     * 验证 getMasterFileClient 正常输入时的处理结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFileStream_success() throws Exception {
        // 准备参数：图片后追加 3MB 内容，模拟大文件；记录源流已被读取的字节数
        byte[] image = ResourceUtil.readBytes("file/erweima.jpg");
        byte[] content = Arrays.copyOf(image, image.length + 3 * 1024 * 1024);
        AtomicLong readCount = new AtomicLong();
        InputStream source = new FilterInputStream(new ByteArrayInputStream(content)) {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public int read() throws IOException {
                int b = super.read();
                readCount.addAndGet(b < 0 ? 0 : 1);
                return b;
            }

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public int read(@NonNull byte[] b, int off, int len) throws IOException {
                int n = super.read(b, off, len);
                readCount.addAndGet(Math.max(n, 0));
                return n;
            }

        };
        // mock Master 文件客户端：上传时校验此前只读取了头部，并读取上传的完整内容
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        when(client.getId()).thenReturn(10L);
        AtomicLong readBeforeUpload = new AtomicLong();
        AtomicReference<byte[]> uploaded = new AtomicReference<>();
        when(client.upload(any(InputStream.class), eq((long) content.length),
                argThat(path -> path.matches("\\d{8}/\\d+/大文件\\.jpg")), eq("image/jpeg"))).thenAnswer(invocation -> {
            readBeforeUpload.set(readCount.get());
            uploaded.set(StreamUtils.copyToByteArray(invocation.<InputStream>getArgument(0)));
            return "https://www.iocoder.cn/大文件.jpg";
        });

        String url = fileService.createFile(source, content.length, "大文件.jpg", null, "text/plain");

        // 断言：上传前只读取了有限的头部，上传内容完整且头部未丢失；不走字节数组上传
        assertEquals("https://www.iocoder.cn/大文件.jpg", url);
        assertTrue(readBeforeUpload.get() < content.length / 2, "上传前不应整体读取文件：" + readBeforeUpload.get());
        assertArrayEquals(content, uploaded.get());
        verify(client, never()).upload(any(byte[].class), anyString(), anyString());
        // 校验数据：类型以实际内容为准，不信任传入的 type
        FileDO file = fileMapper.selectOne(FileDO::getUrl, url);
        assertEquals(10L, file.getConfigId());
        assertEquals("image/jpeg", file.getType());
        assertEquals(content.length, file.getSize());
    }

    /**
     * 核对 getMasterFileClient 在 nameEmpty 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFileStream_nameEmpty() throws Exception {
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        // mock Master 文件客户端
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        when(client.getId()).thenReturn(10L);
        AtomicReference<byte[]> uploaded = new AtomicReference<>();
        when(client.upload(any(InputStream.class), eq((long) content.length), argThat(path -> path.matches(
                "\\d{8}/\\d+/6318848e882d8a7e7e82789d87608f684ee52d41966bfc8cad3ce15aad2b970e\\.jpg")),
                eq("image/jpeg"))).thenAnswer(invocation -> {
            uploaded.set(StreamUtils.copyToByteArray(invocation.<InputStream>getArgument(0)));
            return "https://www.iocoder.cn/sha256.jpg";
        });

        // 调用：与字节数组入口一致，name 为空时按内容摘要命名
        String url = fileService.createFile(new ByteArrayInputStream(content), content.length, null, null, null);

        assertEquals("https://www.iocoder.cn/sha256.jpg", url);
        assertArrayEquals(content, uploaded.get());
        assertEquals(content.length, fileMapper.selectOne(FileDO::getUrl, url).getSize());
    }

    /**
     * 核对 createFile 在 typeNotAllowed_fakeImage 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileStream_typeNotAllowed_fakeImage() {
        for (String text : new String[]{"<html><script>alert(1)</script></html>", "普通文本"}) {
            // 准备参数：后缀和传入类型都是图片，实际内容不是
            byte[] content = text.getBytes(StandardCharsets.UTF_8);

            assertServiceException(() -> fileService.createFile(new ByteArrayInputStream(content), content.length,
                    "头像.jpg", null, "image/jpeg"), FILE_TYPE_NOT_ALLOWED);
            // 断言未上传文件、未保存记录
            verifyNoInteractions(fileConfigService);
            assertEquals(0L, fileMapper.selectCount());
        }
    }

    /**
     * 验证 createFile 在 fileIsEmpty 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileStream_fileIsEmpty() {
        // 调用，并断言异常：声明大小为 0，或声明大小与实际内容不符且内容为空
        assertServiceException(() -> fileService.createFile(new ByteArrayInputStream(new byte[0]), 0,
                "头像.jpg", null, null), FILE_IS_EMPTY);
        assertServiceException(() -> fileService.createFile(new ByteArrayInputStream(new byte[0]), 10,
                "头像.jpg", null, null), FILE_IS_EMPTY);
        verifyNoInteractions(fileConfigService);
    }

    /**
     * 验证 getMasterFileClient 在异常分支抛出 IOException。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateFileStream_uploadFailed() throws Exception {
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        // mock 上传失败
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        when(client.upload(any(InputStream.class), anyLong(), anyString(), anyString()))
                .thenThrow(new IOException("upload failed"));

        assertThrows(IOException.class, () -> fileService.createFile(new ByteArrayInputStream(content),
                content.length, "test.jpg", null, null));
        // 断言未保存记录
        assertEquals(0L, fileMapper.selectCount());
    }

    /**
     * 核对 getFileStream 的调用参数与执行次数。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testGetFileStream() throws Exception {
        FileClient client = mock(FileClient.class);
        when(fileConfigService.getFileClient(eq(10L))).thenReturn(client);
        InputStream content = new ByteArrayInputStream(new byte[]{1});
        when(client.getStream(eq("tudou.jpg"))).thenReturn(content);

        // 调用，并断言：直接返回客户端的文件流，不读取整个内容
        assertSame(content, fileService.getFileStream(10L, "tudou.jpg"));
        verify(client, never()).getContent(anyString());
        // 路径不合法
        assertServiceException(() -> fileService.getFileStream(10L, "../tudou.jpg"), FILE_PATH_INVALID);
    }


    /**
     * 即使多个租户共用存储配置，也不能直接读取其他租户对象、伪造登记或为陌生地址签名。
     *
     * @since 1.0.0
     */
    @Test
    void rejectUnownedObjectsBeforeOpeningStorage() {
        String path = TenantUtils.execute(11L, () -> fileService.generateUploadPath("manual.pdf", "docs"));
        assertTrue(path.startsWith("tenant/11/docs/"));
        TenantUtils.execute(12L, () -> {
            assertNull(fileService.getFileStream(3L, path));
            assertNull(fileService.getFileContent(3L, "tenant/12/missing.pdf"));
            assertServiceException(() -> fileService.createFile(new FileCreateReqVO().setPath(path)), FILE_PATH_INVALID);
            assertServiceException(() -> fileService.presignGetUrl("https://storage.invalid/" + path, 60), FILE_NOT_EXISTS);
            return null;
        });
        verifyNoInteractions(fileConfigService);
    }

    /**
     * 初次上传和历史带查询参数的地址均可续签，登记只保存稳定地址。
     *
     * @since 1.0.0
     */
    @Test
    void renewPrivateObjectUrl() throws Exception {
        FileClient client = mock(FileClient.class);
        when(client.getId()).thenReturn(10L);
        when(fileConfigService.getMasterFileClient()).thenReturn(client);
        when(fileConfigService.getFileClient(10L)).thenReturn(client);
        String stable = "https://files.example.org/tenant/11/image.jpg";
        when(client.upload(any(), any(), any())).thenReturn(stable + "?v=1");
        TenantUtils.execute(11L, () -> {
            String url = fileService.createFile(ResourceUtil.readBytes("file/erweima.jpg"), "image.jpg", null, "image/jpeg");
            assertEquals(stable + "?v=1", url);
            FileDO file = fileMapper.selectList().get(0);
            when(client.presignGetUrl(file.getPath(), 90)).thenReturn(stable + "?v=2");
            assertEquals(stable + "?v=2", fileService.presignGetUrl(url, 90));
            assertEquals(stable, file.getUrl());
            fileMapper.updateById(file.setUrl(url));
            assertEquals(stable + "?v=2", fileService.presignGetUrl(stable + "?v=3", 90));
            return true;
        });
    }

}
