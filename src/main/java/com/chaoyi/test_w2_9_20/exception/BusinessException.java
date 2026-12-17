package com.chaoyi.test_w2_9_20.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
