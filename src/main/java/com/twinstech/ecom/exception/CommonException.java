package com.twinstech.ecom.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CommonException extends RuntimeException {
    private final int code;
    private final Object data;

    public CommonException(String message) {
        this(HttpStatus.BAD_REQUEST.value(), message);
    }

    public CommonException(int code, String message) {
        this(code, message, null);
    }

    public CommonException(int code, String message, Object data) {
        super(message);
        if (code < 400 || code > 599) {
            throw new IllegalArgumentException("Expected an HTTP error status (400-599)");
        }
        this.code = code;
        this.data = data;
    }
}
