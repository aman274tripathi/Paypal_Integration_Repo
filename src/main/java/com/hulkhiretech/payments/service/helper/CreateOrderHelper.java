package com.hulkhiretech.payments.service.helper;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypal.PaypalErrorResponse;
import com.hulkhiretech.payments.paypal.createorder.req.Amount;
import com.hulkhiretech.payments.paypal.createorder.req.CreateOrderRequest;
import com.hulkhiretech.payments.paypal.createorder.req.ExperienceContext;
import com.hulkhiretech.payments.paypal.createorder.req.PaymentSource;
import com.hulkhiretech.payments.paypal.createorder.req.Paypal;
import com.hulkhiretech.payments.paypal.createorder.req.PurchaseUnit;
import com.hulkhiretech.payments.paypal.createorder.res.PPOrderResponse;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.service.UniqueIdGenerator;
import com.hulkhiretech.payments.util.ErrorUtil;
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
	
	//for exception handling and response parsing for create order API call
	public PPOrderResponse processHttpResponse(ResponseEntity<String> httpResponse) {
		log.info("Processing HTTP response: status Code {} , body: {}",
				httpResponse.getStatusCode(), httpResponse.getBody());
		
		if(httpResponse.getStatusCode().is2xxSuccessful()) {
			PPOrderResponse responseObj = jsonUtil.fromJson(
					httpResponse.getBody(), PPOrderResponse.class);
			log.info("Parsed PPOrderResponse: {}", responseObj);
			
			if(responseObj.getId() != null 
					&& responseObj.getStatus() != null
					&& responseObj.getStatus().equals("PAYER_ACTION_REQUIRED")) {
				
				log.info("Order created successfully and is in PAYER_ACTION_REQUIRED status, orderId: {}, paypalStatus: {}",
						responseObj.getId(), responseObj.getStatus()); 
				
				return responseObj;
				
			}
				log.error("Unexpected response status or missing order ID in PPOrderResponse, responseObj: {}", responseObj);
				throw new PaypalProviderException(
						ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorCode(),
						ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorMessage(), 
						HttpStatus.BAD_GATEWAY);
			
		} 
		
		
		log.error("HTTP response indicates failure, status code: {}, body: {}",
				httpResponse.getStatusCode(), httpResponse.getBody());

		// if 4xx or 5xx
		if (httpResponse.getStatusCode().is4xxClientError() ||
				httpResponse.getStatusCode().is5xxServerError()) {
			log.error("HTTP error response from PayPal: Status code {}, Response body: {}",
					httpResponse.getStatusCode(), httpResponse.getBody());
			
			PaypalErrorResponse errorResponse = jsonUtil.fromJson(
					httpResponse.getBody(), PaypalErrorResponse.class);
			log.info("Parsed PaypalErrorResponse: {}", errorResponse);
			
			if(errorResponse.getName() == null || 
					errorResponse.getError() == null) {
				log.info("Valid Error response from PayPal is contains fields,name or error {}",errorResponse);
					
				String dynamicErrorMessage = ErrorUtil.generateErrorMessage(errorResponse);
				log.info("Generated dynamic error message: {}", dynamicErrorMessage);
				
					throw new PaypalProviderException(
							ErrorCodeEnum.PAYPAL_ERROR.getErrorCode(),
							dynamicErrorMessage,
							HttpStatus.valueOf(httpResponse.getStatusCode().value()));
				
			}
				log.error("Invalid error response from PayPal, missing expected fields, name and error, errorResponse: {}", errorResponse);
		}
		
		//1xx , 3xx or any other unexpected status code
		log.info("Received unexpected HTTP response from PayPal, status code: {}, body: {}", 
				httpResponse.getStatusCode(), httpResponse.getBody());
		throw new PaypalProviderException(
				ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorCode(),
				ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorMessage(), 
				HttpStatus.BAD_GATEWAY);
	}
	
	
}
