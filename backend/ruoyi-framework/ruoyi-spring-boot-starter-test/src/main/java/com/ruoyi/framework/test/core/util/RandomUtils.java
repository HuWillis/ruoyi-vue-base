package com.ruoyi.framework.test.core.util;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 随机工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class RandomUtils {

    /**
     * RANDOM字符串长度。
     *
     * @since 1.0.0
     */
    private static final int RANDOM_STRING_LENGTH = 10;

    /**
     * TINYINT类型的取值上限。
     *
     * @since 1.0.0
     */
    private static final int TINYINT_MAX = 127;

    /**
     * RANDOM日期最大。
     *
     * @since 1.0.0
     */
    private static final int RANDOM_DATE_MAX = 30;

    /**
     * RANDOM集合长度。
     *
     * @since 1.0.0
     */
    private static final int RANDOM_COLLECTION_LENGTH = 5;

    /**
     * Podam工厂。
     *
     * @since 1.0.0
     */
    private static final PodamFactory PODAM_FACTORY = new PodamFactoryImpl();

    static {
        // 字符串
        PODAM_FACTORY.getStrategy().addOrReplaceTypeManufacturer(String.class,
                (dataProviderStrategy, attributeMetadata, map) -> randomString());
        // Integer
        PODAM_FACTORY.getStrategy().addOrReplaceTypeManufacturer(Integer.class, (dataProviderStrategy, attributeMetadata, map) -> {
            // 如果是 status 的字段，返回 0 或 1
            if ("status".equals(attributeMetadata.getAttributeName())) {
                return RandomUtil.randomEle(CommonStatusEnum.values()).getStatus();
            }
            // 如果是 type、status 结尾的字段，返回 tinyint 范围
            if (StrUtil.endWithAnyIgnoreCase(attributeMetadata.getAttributeName(),
                    "type", "status", "category", "scope", "result")) {
                return RandomUtil.randomInt(0, TINYINT_MAX + 1);
            }
            return RandomUtil.randomInt();
        });
        // BigDecimal：限制精度在 DECIMAL(10,2) 范围内，避免 H2 等数据库溢出
        PODAM_FACTORY.getStrategy().addOrReplaceTypeManufacturer(BigDecimal.class,
                (dataProviderStrategy, attributeMetadata, map) ->
                        BigDecimal.valueOf(RandomUtil.randomInt(0, 10000000), 2));
        // LocalDateTime
        PODAM_FACTORY.getStrategy().addOrReplaceTypeManufacturer(LocalDateTime.class,
                (dataProviderStrategy, attributeMetadata, map) -> randomLocalDateTime());
        // Boolean
        PODAM_FACTORY.getStrategy().addOrReplaceTypeManufacturer(Boolean.class, (dataProviderStrategy, attributeMetadata, map) -> {
            // 如果是 deleted 的字段，返回非删除
            if ("deleted".equals(attributeMetadata.getAttributeName())) {
                return false;
            }
            return RandomUtil.randomBoolean();
        });
    }

    /**
     * 为测试构造字符串。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    public static String randomString() {
        return RandomUtil.randomString(RANDOM_STRING_LENGTH);
    }

    /**
     * 生成测试用的长整型编号。
     *
     * @return 生成的测试编号
     * @since 1.0.0
     */
    public static Long randomLongId() {
        return RandomUtil.randomLong(0, Long.MAX_VALUE);
    }

    /**
     * 生成测试用整数。
     *
     * @return 生成的测试整数
     * @since 1.0.0
     */
    public static Integer randomInteger() {
        return RandomUtil.randomInt(0, Integer.MAX_VALUE);
    }

    /**
     * 为测试构造日期。
     *
     * @return 随机生成的日期
     * @since 1.0.0
     */
    public static Date randomDate() {
        return RandomUtil.randomDay(0, RANDOM_DATE_MAX);
    }

    /**
     * 为测试构造本地日期时间。
     *
     * @return 生成的测试日期时间
     * @since 1.0.0
     */
    public static LocalDateTime randomLocalDateTime() {
        // 设置 Nano 为零的原因，避免 MySQL、H2 存储不到时间戳
        return LocalDateTimeUtil.of(randomDate()).withNano(0);
    }

    /**
     * 生成测试用的短整型数值。
     *
     * @return 生成的短整型数值
     * @since 1.0.0
     */
    public static Short randomShort() {
        return (short) RandomUtil.randomInt(0, Short.MAX_VALUE);
    }

    /**
     * 为测试构造元素集合。
     *
     * @param <T> 数据类型
     * @param clazz 目标类型
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T> Set<T> randomSet(Class<T> clazz) {
        return Stream.iterate(0, i -> i).limit(RandomUtil.randomInt(1, RANDOM_COLLECTION_LENGTH))
                .map(i -> randomPojo(clazz)).collect(Collectors.toSet());
    }

    /**
     * 为测试构造通用状态。
     *
     * @return 随机生成的有效状态值
     * @since 1.0.0
     */
    public static Integer randomCommonStatus() {
        return RandomUtil.randomEle(CommonStatusEnum.values()).getStatus();
    }

    /**
     * 为测试构造电子邮箱。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    public static String randomEmail() {
        return randomString() + "@qq.com";
    }

    /**
     * 为测试构造手机号码。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    public static String randomMobile() {
        return "13800138" + RandomUtil.randomNumbers(3);
    }

    /**
     * 生成测试用的访问地址。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    public static String randomURL() {
        return "https://www.iocoder.cn/" + randomString();
    }

    /**
     * 为测试构造指定类型的对象。
     *
     * @param <T> 数据类型
     * @param clazz 目标类型
     * @param consumers 消费者集合
     * @return 构造并填充字段后的测试对象
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> T randomPojo(Class<T> clazz, Consumer<T>... consumers) {
        T pojo = PODAM_FACTORY.manufacturePojo(clazz);
        // 非空时，回调逻辑。通过它，可以实现 Pojo 的进一步处理
        if (ArrayUtil.isNotEmpty(consumers)) {
            Arrays.stream(consumers).forEach(consumer -> consumer.accept(pojo));
        }
        return pojo;
    }

    /**
     * 为测试构造指定类型的对象。
     *
     * @param <T> 数据类型
     * @param clazz 目标类型
     * @param type 类型
     * @param consumers 消费者集合
     * @return 构造并填充字段后的测试对象
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> T randomPojo(Class<T> clazz, Type type, Consumer<T>... consumers) {
        T pojo = PODAM_FACTORY.manufacturePojo(clazz, type);
        // 非空时，回调逻辑。通过它，可以实现 Pojo 的进一步处理
        if (ArrayUtil.isNotEmpty(consumers)) {
            Arrays.stream(consumers).forEach(consumer -> consumer.accept(pojo));
        }
        return pojo;
    }

    /**
     * 为测试构造指定类型的对象列表。
     *
     * @param <T> 数据类型
     * @param clazz 目标类型
     * @param consumers 消费者集合
     * @return 匹配记录列表
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> List<T> randomPojoList(Class<T> clazz, Consumer<T>... consumers) {
        int size = RandomUtil.randomInt(1, RANDOM_COLLECTION_LENGTH);
        return randomPojoList(clazz, size, consumers);
    }

    /**
     * 为测试构造指定类型的对象列表。
     *
     * @param <T> 数据类型
     * @param clazz 目标类型
     * @param size 大小
     * @param consumers 消费者集合
     * @return 匹配记录列表
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> List<T> randomPojoList(Class<T> clazz, int size, Consumer<T>... consumers) {
        return Stream.iterate(0, i -> i).limit(size).map(o -> randomPojo(clazz, consumers))
                .collect(Collectors.toList());
    }

}
