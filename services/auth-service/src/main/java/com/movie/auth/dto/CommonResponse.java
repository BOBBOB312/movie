package com.movie.auth.dto;

/**
 * 通用响应封装类。
 * <p>
 * 用于统一封装API响应格式，包含状态码、消息和数据。
 * 成功响应的code为0，失败响应的code大于0。
 *
 * @param <T> 数据类型
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
public class CommonResponse<T> {

    /**
     * 响应状态码，0表示成功，非0表示失败
     */
    private int code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 构造通用响应。
     *
     * @param code    状态码
     * @param message 消息
     * @param data    数据
     */
    public CommonResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 创建成功响应。
     *
     * @param data 数据
     * @param <T>  数据类型
     * @return 成功响应
     */
    public static <T> CommonResponse<T> ok(T data) {
        return new CommonResponse<>(0, "success", data);
    }

    /**
     * 创建失败响应。
     *
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 失败响应
     */
    public static <T> CommonResponse<T> fail(String message) {
        return new CommonResponse<>(1, message, null);
    }

    /**
     * 创建失败响应。
     *
     * @param code    错误码
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 失败响应
     */
    public static <T> CommonResponse<T> fail(int code, String message) {
        return new CommonResponse<>(code, message, null);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
