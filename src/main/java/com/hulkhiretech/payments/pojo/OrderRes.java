package com.hulkhiretech.payments.pojo;

import lombok.Data;

@Data
public class OrderRes {

	private String OrderId;

	private String paypalStatus;

	private String redirectUrl;
}
