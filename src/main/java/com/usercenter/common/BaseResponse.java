package com.usercenter.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用响应类
 *
 * @param <T> 响应数据类型
 */
@Data
public class BaseResponse<T> implements Serializable {

    /**
     * 状态码：0表示成功，非0表示失败
     */
    private int code;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 成功响应构造器
     *
     * @param data 响应数据
     */
    public BaseResponse(T data) {
        this(200, data, "success");
    }

    /**
     * 带消息的成功响应构造器
     *
     * @param data    响应数据
     * @param message 响应消息
     */
    public BaseResponse(T data, String message) {
        this(200, data, message);
    }

    /**
     * 完整响应构造器
     *
     * @param code    状态码
     * @param data    响应数据
     * @param message 响应消息
     */
    public BaseResponse(int code, T data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }

    /**
     * 错误响应构造器（无数据）
     *
     * @param code    错误状态码
     * @param message 错误消息
     */
    public BaseResponse(int code, String message) {
        this(code, null, message);
    }
}