package com.hulkhiretech.payments.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.ToString;

/**
 * Runtime exception used across the PayPal provider service to carry an error code,
 * an error message and an associated HTTP status.
 */
@Getter
@ToString 
public class PaypalProviderException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private String errorCode;

    private String errorMessage;

    private HttpStatus httpStatus;

    public PaypalProviderException(String errorCode, String errorMessage, HttpStatus httpStatus) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.httpStatus = httpStatus;
    }

    
}
