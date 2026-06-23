package com.lab.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 权限工具类
 */
public class AuthUtil {

    /**
     * 从请求中获取用户ID
     */
    public static Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    /**
     * 从请求中获取用户名
     */
    public static String getUsername(HttpServletRequest request) {
        return (String) request.getAttribute("username");
    }

    /**
     * 从请求中获取用户角色
     */
    public static Integer getRole(HttpServletRequest request) {
        return (Integer) request.getAttribute("role");
    }

    /**
     * 判断是否为管理员
     */
    public static boolean isAdmin(HttpServletRequest request) {
        Integer role = getRole(request);
        return role != null && role == 2;
    }

    /**
     * 判断是否为教师
     */
    public static boolean isTeacher(HttpServletRequest request) {
        Integer role = getRole(request);
        return role != null && role == 1;
    }

    /**
     * 判断是否为学生
     */
    public static boolean isStudent(HttpServletRequest request) {
        Integer role = getRole(request);
        return role != null && role == 0;
    }

    /**
     * 判断是否为管理员或教师
     */
    public static boolean isAdminOrTeacher(HttpServletRequest request) {
        Integer role = getRole(request);
        return role != null && (role == 1 || role == 2);
    }
}
