package com.ruoyi.framework.mybatis.core.type;

import cn.hutool.core.lang.Assert;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.extra.spring.SpringUtil;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 字段字段的 TypeHandler 实现类，基于 {@link AES} 实现。
 * <p>
 * 可通过 jasypt.encryptor.password 配置项，设置密钥
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class EncryptTypeHandler extends BaseTypeHandler<String> {

    /**
     * 指定加密器的属性名。
     *
     * @since 1.0.0
     */
    private static final String ENCRYPTOR_PROPERTY_NAME = "mybatis-plus.encryptor.password";

    /**
     * AES加解密工具。
     *
     * @since 1.0.0
     */
    private static AES aes;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, encrypt(parameter));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return decrypt(value);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return decrypt(value);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return decrypt(value);
    }

    /**
     * 将密文还原为原始内容。
     *
     * @param value 值
     * @return 处理后的字符串，无结果时为 null
     * @since 1.0.0
     */
    private static String decrypt(String value) {
        if (value == null) {
            return null;
        }
        return getEncryptor().decryptStr(value);
    }

    /**
     * 按指定规则加密输入内容。
     *
     * @param rawValue raw值
     * @return 处理后的字符串，无结果时为 null
     * @since 1.0.0
     */
    public static String encrypt(String rawValue) {
        if (rawValue == null) {
            return null;
        }
        return getEncryptor().encryptBase64(rawValue);
    }

    /**
     * 获取字段加密器。
     *
     * @return 字段加密器
     * @since 1.0.0
     */
    private static AES getEncryptor() {
        if (aes != null) {
            return aes;
        }
        // 构建 AES
        String password = SpringUtil.getProperty(ENCRYPTOR_PROPERTY_NAME);
        Assert.notEmpty(password, "配置项({}) 不能为空", ENCRYPTOR_PROPERTY_NAME);
        aes = SecureUtil.aes(password.getBytes());
        return aes;
    }

}
