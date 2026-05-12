package com.cloudlibrary.common;

/**
 * 业务异常类，用于处理业务逻辑中的异常情况
 */
public class BusinessException extends RuntimeException {
    /**
     * 构造业务异常
     * @param message 异常消息
     */
    public BusinessException(String message) {
        super(message);
    }
}

