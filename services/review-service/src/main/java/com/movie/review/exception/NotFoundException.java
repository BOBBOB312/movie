package com.movie.review.exception;

/**
 * 资源不存在异常。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(404, message);
    }
}
