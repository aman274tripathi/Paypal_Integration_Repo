package com.hulkhiretech.payments.service.helper;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypal.createorder.req.Amount;
import com.hulkhiretech.payments.paypal.createorder.req.CreateOrderRequest;
import com.hulkhiretech.payments.paypal.createorder.req.ExperienceContext;
import com.hulkhiretech.payments.paypal.createorder.req.PaymentSource;
import com.hulkhiretech.payments.paypal.createorder.req.Paypal;
import com.hulkhiretech.payments.paypal.createorder.req.PurchaseUnit;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.service.UniqueIdGenerator;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateOrderHelper {
	
	private final UniqueIdGenerator uniqueIdGenerator;

	@Value("${paypal.createOrderUrl}")
	private String paypalCreateOrderUrl;
	

	private final JsonUtil jsonUtil;

	

	public HttpRequest prepareCreateOrderReq(CreateOrderReq createOrderReq, String accessToken) {
		
		HttpHeaders ourCustomHeaders = new HttpHeaders();
		ourCustomHeaders.setBearerAuth(accessToken);
		ourCustomHeaders.set(Constant.PAY_PAL_REQUEST_ID, 
				uniqueIdGenerator.getUniqueRedId());
		ourCustomHeaders.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

		String requestBodyJason = prepareRequestBody(createOrderReq);
		log.info("Prepared request json: {}", requestBodyJason);

		HttpRequest httpRequest = HttpRequest
				.builder()
				.httpMethod(HttpMethod.POST)
				.url(paypalCreateOrderUrl)
				.httpHeaders(ourCustomHeaders)
				.body(requestBodyJason)
				.build();
		return httpRequest;
	}

	private String prepareRequestBody(CreateOrderReq createOrderReq) {

		ExperienceContext experienceContext = new ExperienceContext();
		experienceContext.setPaymentMethodPreference(Constant.IMMEDIATE_PAYMENT_REQUIRED);
		experienceContext.setLandingPage(Constant.LOGIN);
		experienceContext.setShippingPreference(Constant.NO_SHIPPING);
		experienceContext.setUserAction(Constant.PAY_NOW);
		experienceContext.setReturnUrl(createOrderReq.getReturnUrl());
		experienceContext.setCancelUrl(createOrderReq.getCancelUrl());

		// Paypal
		Paypal paypal = new Paypal();
		paypal.setExperienceContext(experienceContext);

		// Payment Source
		PaymentSource paymentSource = new PaymentSource();
		paymentSource.setPaypal(paypal);

		// Amount
		Amount amount = new Amount();
		amount.setCurrencyCode(createOrderReq.getCurrency());
		amount.setValue(String.valueOf(createOrderReq.getAmount()));

		// Purchase Unit
		PurchaseUnit purchaseUnit = new PurchaseUnit();
		purchaseUnit.setAmount(amount);

		// Main Request Object
		CreateOrderRequest request = new CreateOrderRequest();
		request.setIntent(Constant.CAPTURE);
		request.setPaymentSource(paymentSource);
		request.setPurchaseUnits(List.of(purchaseUnit));

		// Convert Java Object to JSON
		String reqJson = jsonUtil.toJson(request);
		log.info("Preoared CreateOrderRequest JSON using JsonUtil: {}", reqJson);
		return reqJson;

	}
}
