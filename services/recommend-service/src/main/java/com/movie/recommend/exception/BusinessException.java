package com.movie.recommend.exception;

/**
 * 业务异常基类。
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
