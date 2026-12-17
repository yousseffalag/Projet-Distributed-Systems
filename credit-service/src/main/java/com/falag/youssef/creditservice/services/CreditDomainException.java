package com.falag.youssef.creditservice.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CreditDomainException extends RuntimeException {
    public CreditDomainException(String message) {
        super(message);
    }
}
