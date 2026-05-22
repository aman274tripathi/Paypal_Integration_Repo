package com.hulkhiretech.payments.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.OrderRes;
import com.hulkhiretech.payments.service.interfaces.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("v1/orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderRes> createOrder(@RequestBody CreateOrderReq createOrderReq) {
    	log.info("Create order request received with details: {}", createOrderReq);
    	
    	
    	int val1=10;
    	int val2=5;
    	 
    	if(val2==0) {
			throw new PaypalProviderException(
					ErrorCodeEnum.DIVISION_BY_ZERO.getErrorCode(),
					ErrorCodeEnum.DIVISION_BY_ZERO.getErrorMessage(), 
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
    	int c=val1/val2 ;
    	log.info("Result of division: {}", c);
    	
		log.info("Received request to create order");
		OrderRes response = orderService.createOrder(createOrderReq);
	
		log.info("Order creation response: {}", response);
		return ResponseEntity.ok(response);   
	}
    
    @PostMapping("/{orderId}/capture")
    public String captureOrder(@PathVariable String orderId) {
    	
    	log.info("Capture order called with  orderId: {}", orderId);
		
		
		return "Capture order called with  orderId: " + orderId;
    }	
    
    
    
    
}
