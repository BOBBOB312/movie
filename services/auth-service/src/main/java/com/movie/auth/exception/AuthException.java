package com.movie.auth.exception;

/**
 * 认证相关异常。
 * <p>
 * 用于处理认证相关的业务异常，如密码错误、Token无效等。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
public class AuthException extends BusinessException {

    /**
     * 构造认证异常。
     *
     * @param message 错误信息
     */
    public AuthException(String message) {
        super(4002, message);
    }

    /**
     * 构造认证异常。
     *
     * @param code    错误码
     * @param message 错误信息
     */
    public AuthException(int code, String message) {
        super(code, message);
    }
}
