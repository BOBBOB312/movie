package com.movie.auth.controller;

import com.movie.auth.dto.CommonResponse;
import com.movie.auth.exception.AuthException;
import com.movie.auth.exception.BusinessException;
import com.movie.auth.exception.UserException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 * <p>
 * 统一处理控制器层抛出的异常，将异常转换为标准的 {@link CommonResponse} 格式返回给客户端。
 * 支持处理业务异常和运行时异常。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     *
     * @param ex 业务异常
     * @return 包含错误信息的统一响应
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<String> handleBusinessException(BusinessException ex) {
        return CommonResponse.fail(ex.getCode(), ex.getMessage());
    }

    /**
     * 处理用户相关异常。
     *
     * @param ex 用户异常
     * @return 包含错误信息的统一响应
     */
    @ExceptionHandler(UserException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<String> handleUserException(UserException ex) {
        return CommonResponse.fail(ex.getCode(), ex.getMessage());
    }

    /**
     * 处理认证相关异常。
     *
     * @param ex 认证异常
     * @return 包含错误信息的统一响应
     */
    @ExceptionHandler(AuthException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public CommonResponse<String> handleAuthException(AuthException ex) {
        return CommonResponse.fail(ex.getCode(), ex.getMessage());
    }

    /**
     * 处理运行时异常。
     *
     * @param ex 运行时异常
     * @return 包含错误信息的统一响应
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<String> handleRuntimeException(RuntimeException ex) {
        return CommonResponse.fail(ex.getMessage());
    }
}
