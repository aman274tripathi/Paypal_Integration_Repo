package com.hulkhiretech.payments.service.impl;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.service.TokenService;
import com.hulkhiretech.payments.service.interfaces.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements OrderService {
    
	private final TokenService tokenService;

	@Override
	public String createOrder() {
		
		String accessToken = tokenService.getAccessToken();
		log.info("Access token obtained: {}", accessToken);
		
		//Todo: implement actual order creation logic here using the access token, for now we return a dummy response
		
		return accessToken;
	}

	@Override
	public String captureOrder() {
		// TODO Auto-generated method stub
		return null;
	}
}
