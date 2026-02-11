package com.movie.review.exception;

/**
 * 权限不足异常。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
public class ForbiddenException extends BusinessException {

    public ForbiddenException(String message) {
        super(403, message);
    }
}
