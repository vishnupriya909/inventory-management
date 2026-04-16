package com.inventorymanagement.shared.exception;

import org.springframework.http.HttpStatus;

// 400 Bad Request
public class BadRequestException extends AppException {
    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST");
    }
}
