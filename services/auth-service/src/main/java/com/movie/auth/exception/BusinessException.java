package com.movie.auth.exception;

/**
 * 业务异常基类。
 * <p>
 * 用于封装业务逻辑层面的异常，如用户不存在、密码错误等。
 * 区别于系统异常（如数据库连接失败），业务异常通常有明确的错误信息可以展示给用户。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
public class BusinessException extends RuntimeException {

    /**
     * 错误码，用于前端根据错误码进行特定处理
     */
    private final int code;

    /**
     * 构造业务异常。
     *
     * @param message 错误信息
     */
    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    /**
     * 构造业务异常。
     *
     * @param code    错误码
     * @param message 错误信息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造业务异常。
     *
     * @param message 错误信息
     * @param cause   原始异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 400;
    }

    /**
     * 获取错误码。
     *
     * @return 错误码
     */
    public int getCode() {
        return code;
    }
}
