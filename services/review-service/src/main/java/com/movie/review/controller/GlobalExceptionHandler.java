package com.movie.review.controller;

import com.movie.review.dto.CommonResponse;
import com.movie.review.exception.BusinessException;
import com.movie.review.exception.ForbiddenException;
import com.movie.review.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<String> handleBusinessException(BusinessException ex) {
        return CommonResponse.fail(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CommonResponse<String> handleNotFoundException(NotFoundException ex) {
        return CommonResponse.fail(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public CommonResponse<String> handleForbiddenException(ForbiddenException ex) {
        return CommonResponse.fail(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<String> handleRuntimeException(RuntimeException ex) {
        return CommonResponse.fail(ex.getMessage());
    }
}
