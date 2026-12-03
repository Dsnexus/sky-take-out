package com.sky.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 密码加密工具。
 * 新密码统一使用 BCrypt 存储，同时兼容历史 MD5 密文，便于存量数据平滑迁移。
 */
public final class PasswordUtil {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    private static final String MD5_PATTERN = "^[a-fA-F0-9]{32}$";

    private PasswordUtil() {
    }

    /**
     * 生成 BCrypt 密文
     */
    public static String encode(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    /**
     * 校验原始密码与数据库密文是否匹配（支持 BCrypt 与历史 MD5）
     */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (isMd5(storedPassword)) {
            return storedPassword.equalsIgnoreCase(
                    DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8)));
        }
        return ENCODER.matches(rawPassword, storedPassword);
    }

    /**
     * 历史 MD5 密文在登录成功后应升级为 BCrypt
     */
    public static boolean needsUpgrade(String storedPassword) {
        return storedPassword != null && isMd5(storedPassword);
    }

    private static boolean isMd5(String value) {
        return value.matches(MD5_PATTERN);
    }
}
