package com.movie.auth.exception;

/**
 * 用户相关异常。
 * <p>
 * 用于处理用户相关的业务异常，如用户不存在、用户名已存在等。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
public class UserException extends BusinessException {

    /**
     * 构造用户异常。
     *
     * @param message 错误信息
     */
    public UserException(String message) {
        super(4001, message);
    }

    /**
     * 构造用户异常。
     *
     * @param code    错误码
     * @param message 错误信息
     */
    public UserException(int code, String message) {
        super(code, message);
    }
}
