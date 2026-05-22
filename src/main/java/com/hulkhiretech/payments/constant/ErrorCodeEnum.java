package com.hulkhiretech.payments.constant;

import lombok.Getter;


@Getter

public enum ErrorCodeEnum {

    DIVISION_BY_ZERO("30001", "val2 cannot be zero for division operation"),
    GENERIC_ERROR("30000", "Generic error occurred, please try after some time"),
	NAME_NULL("30002", "Name is null, cannot proceed with the operation"),
	UNABLE_TO_CONNECT_TO_PAYPAL("30003", "Unable to connect to PayPal,please try after some time"),
	INVALID_PAYPAL_RESPONSE("30004", "Invalid response received from PayPal"), 
	PAYPAL_ERROR("30005", "<Dynamically set based on PayPal error response>"),;

	
    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

}
