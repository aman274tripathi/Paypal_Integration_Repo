package com.hulkhiretech.payments.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServicceEngine;
import com.hulkhiretech.payments.paypal.PaypalErrorResponse;
import com.hulkhiretech.payments.paypal.createorder.res.Link;
import com.hulkhiretech.payments.paypal.createorder.res.PPOrderResponse;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.OrderRes;
import com.hulkhiretech.payments.service.TokenService;
import com.hulkhiretech.payments.service.helper.CreateOrderHelper;
import com.hulkhiretech.payments.service.interfaces.OrderService;
import com.hulkhiretech.payments.util.ErrorUtil;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final TokenService tokenService;
	
	private final CreateOrderHelper createOrderHelper;
	
	private final HttpServicceEngine httpServicceEngine;
	
	private final JsonUtil jsonUtil;


	@Override
	public OrderRes createOrder(CreateOrderReq createOrderReq) {
		log.info("Creating order CreateOrderReq: {}", createOrderReq);

		String accessToken = tokenService.getAccessToken();
		log.info("Access token obtained: acessToken:{}", accessToken);

		HttpRequest httpRequest = createOrderHelper.prepareCreateOrderReq(createOrderReq, accessToken);

		ResponseEntity<String> httpResponse = httpServicceEngine.makehttpcall(httpRequest);
		log.info("httpServicceEngine httpResponse: {}", httpResponse);

		PPOrderResponse responseObj =createOrderHelper.processHttpResponse(httpResponse);
		
		
		log.info("Parsed PPOrderResponse: {}", responseObj);
		
		OrderRes orderRes = new OrderRes();
		orderRes.setOrderId(responseObj.getId());
		orderRes.setPaypalStatus(responseObj.getStatus());
		
		//used java Stream to find and read PPOrderResponse links OrderRes Links with ref = payer-action And return that href feild
		List<Link> links = responseObj.getLinks();
		String paypalActionLink = links.stream()
				.filter(link -> "payer-action".equals(link.getRel()))
				.findFirst()
				.map(Link::getHref)
				.orElse(null);
		
		orderRes.setRedirectUrl(paypalActionLink);
		log.info("Prepared OrderRes: {}", orderRes);
		

		return orderRes ;
	}

	

	@Override
	public String captureOrder() {
		// TODO Auto-generated method stub
		return null;
	}
	
}

	 
	
	

