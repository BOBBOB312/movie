package com.movie.movie.exception;

/**
 * 业务异常基类。
 * <p>
 * 用于封装业务逻辑层面的异常，如资源不存在、权限不足等。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
