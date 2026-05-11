package com.hulkhiretech.payments.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
