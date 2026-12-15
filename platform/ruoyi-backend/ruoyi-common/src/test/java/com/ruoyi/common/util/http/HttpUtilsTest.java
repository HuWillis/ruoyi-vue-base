package com.ruoyi.common.util.http;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link HttpUtils} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class HttpUtilsTest {

    /**
     * 核对 encodeUrlPath 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testEncodeUrlPath() {
        String path = "avatar/中文 100%+文件.jpg";

        String result = HttpUtils.encodeUrlPath(path);

        assertEquals("avatar/%E4%B8%AD%E6%96%87%20100%25+%E6%96%87%E4%BB%B6.jpg", result);
    }

    /**
     * 核对 decodeUrlPath 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testDecodeUrlPath() {
        // 准备参数：+ 是路径字符，不应该按 query parameter 语义解码为空格
        String path = "avatar/%E4%B8%AD%E6%96%87%20100%25+%E6%96%87%E4%BB%B6.jpg";

        String result = HttpUtils.decodeUrlPath(path);

        assertEquals("avatar/中文 100%+文件.jpg", result);
    }

    /**
     * 核对 removeUrlPathQueryAndFragment 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testRemoveUrlPathQueryAndFragment() {
        assertEquals("avatar/test.jpg", HttpUtils.removeUrlPathQueryAndFragment("avatar/test.jpg?token=1#preview"));
        assertEquals("avatar/test.jpg", HttpUtils.removeUrlPathQueryAndFragment("avatar/test.jpg#preview?token=1"));
    }

    /**
     * 核对 replaceUrlQuery 在 replace 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testReplaceUrlQuery_replace() {
        String url = "https://www.iocoder.cn/path?a=1&b=2";
        String result = HttpUtils.replaceUrlQuery(url, "a", "3");
        // 断言：被替换的 key 会移到末尾，原顺序的其它参数保留
        assertEquals("https://www.iocoder.cn/path?b=2&a=3", result);
    }

    /**
     * 核对 replaceUrlQuery 在 add 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testReplaceUrlQuery_add() {
        String url = "https://www.iocoder.cn/path?a=1";
        String result = HttpUtils.replaceUrlQuery(url, "b", "2");
        assertEquals("https://www.iocoder.cn/path?a=1&b=2", result);
    }

    /**
     * 核对 replaceUrlQuery 在 noQuery 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testReplaceUrlQuery_noQuery() {
        // 准备参数：原 URL 没有 query
        String url = "https://www.iocoder.cn/path";
        String result = HttpUtils.replaceUrlQuery(url, "a", "1");
        assertEquals("https://www.iocoder.cn/path?a=1", result);
    }

    /**
     * 核对 replaceUrlQuery 在 emptyValue 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testReplaceUrlQuery_emptyValue() {
        // 准备参数：value 为空字符串
        String url = "https://www.iocoder.cn/path?a=1";
        String result = HttpUtils.replaceUrlQuery(url, "a", "");
        // 断言：保留 key，value 为空
        assertEquals("https://www.iocoder.cn/path?a=", result);
    }

}
