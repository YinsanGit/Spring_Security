package com.example.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Marks this exception as returning 401 Unauthorized
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UnauthorizedException extends RuntimeException {

    private final String code;

    public UnauthorizedException(String message) {
        super(message);
        this.code = String.valueOf(HttpStatus.UNAUTHORIZED.value());
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
        this.code = String.valueOf(HttpStatus.UNAUTHORIZED.value());
    }



    public String getCode() {
        return code;
    }
}