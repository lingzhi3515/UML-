package com.shop.product.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    // 成功状态码
    public static final Integer CODE_SUCCESS = 200;
    // 失败状态码
    public static final Integer CODE_ERROR = 500;

    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // 成功，无数据
    public static <T> Result<T> ok() {
        return new Result<>(CODE_SUCCESS, "成功", null);
    }

    // 成功，带消息
    public static <T> Result<T> ok(String message) {
        return new Result<>(CODE_SUCCESS, message, null);
    }

    // 成功，带数据
    public static <T> Result<T> ok(T data) {
        return new Result<>(CODE_SUCCESS, "成功", data);
    }

    // 成功，带消息和数据
    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(CODE_SUCCESS, message, data);
    }

    // 失败，默认消息
    public static <T> Result<T> fail() {
        return new Result<>(CODE_ERROR, "失败", null);
    }

    // 失败，自定义消息
    public static <T> Result<T> fail(String message) {
        return new Result<>(CODE_ERROR, message, null);
    }

    // 失败，自定义状态码和消息
    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    // 兼容原有方法
    public static <T> Result<T> success(T data) {
        return ok(data);
    }

    public static <T> Result<T> success(String message, T data) {
        return ok(message, data);
    }

    public static <T> Result<T> error(String message) {
        return fail(message);
    }

    public static <T> Result<T> error(Integer code, String message) {
        return fail(code, message);
    }

    // 判断是否成功
    public boolean isSuccess() {
        return CODE_SUCCESS.equals(this.code);
    }
}