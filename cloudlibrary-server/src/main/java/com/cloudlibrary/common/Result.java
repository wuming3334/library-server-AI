package com.cloudlibrary.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结果类，用于封装API返回数据
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private int code;        // 状态码
    private String message;  // 响应消息
    private T data;          // 响应数据

    /**
     * 成功响应
     * @param data 响应数据
     * @return 成功的结果对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /**
     * 失败响应
     * @param message 错误消息
     * @return 失败的结果对象
     */
    public static <T> Result<T> fail(String message) {
        return new Result<>(400, message, null);
    }
}

