package com.cloudlibrary.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类，提供获取当前登录用户信息的静态方法
 */
public class SecurityUtils {
    // 私有构造器防止实例化
    private SecurityUtils() {}

    /**
     * 获取当前登录用户的用户名
     * @return 当前用户名，未登录则返回null
     */
    public static String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) return null;
        return String.valueOf(auth.getPrincipal());
    }
}

