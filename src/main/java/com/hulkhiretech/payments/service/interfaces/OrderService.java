package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.OrderRes;

public interface OrderService {
    
	OrderRes createOrder(CreateOrderReq createOrderReq);// TODO: define parameters and return type as needed for order creation
    
	String captureOrder();// TODO: define parameters and return type as needed for order capture
}
