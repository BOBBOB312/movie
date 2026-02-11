package com.movie.recommend.dto;

/**
 * 通用响应封装类。
 * <p>
 * 用于统一封装API响应格式，包含状态码、消息和数据。
 *
 * @param <T> 数据类型
 * @author MovieHub Team
 * @since 1.0.0
 */
public class CommonResponse<T> {

    private int code;
    private String message;
    private T data;

    public CommonResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> CommonResponse<T> ok(T data) {
        return new CommonResponse<>(0, "success", data);
    }

    public static <T> CommonResponse<T> fail(String message) {
        return new CommonResponse<>(1, message, null);
    }

    public static <T> CommonResponse<T> fail(int code, String message) {
        return new CommonResponse<>(code, message, null);
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
