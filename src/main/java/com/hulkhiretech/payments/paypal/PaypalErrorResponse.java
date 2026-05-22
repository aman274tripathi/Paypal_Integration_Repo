package com.hulkhiretech.payments.paypal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaypalErrorResponse {

    private String name;

    private String message;

    private String error;

    @JsonProperty("error_description")
    private String errorDescription;

    private List<ErrorDetail> details;

}
