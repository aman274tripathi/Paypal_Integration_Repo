package com.hulkhiretech.payments.pojo;

import lombok.Data;

@Data
public class CreateOrderReq {
	
	private String currency; //currency code, e.g., "USD"
	private Double amount;   //amount in smallest currency unit, e.g., "1000" for $10.00
	private String returnUrl; //URL to redirect after payment completion
	private String cancelUrl; //URL to redirect if payment is cancelled
}
