package com.hulkhiretech.payments.paypal.createorder.req;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class CreateOrderRequest {

	   @JsonProperty("intent")
	    private String intent;

	    @JsonProperty("payment_source")
	    private PaymentSource paymentSource;

	    @JsonProperty("purchase_units")
	    private List<PurchaseUnit> purchaseUnits;
    
}
