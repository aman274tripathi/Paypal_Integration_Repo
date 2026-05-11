package com.hulkhiretech.payments.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

//for generating unique request ids for PayPal API calls,
//to ensure idempotency and traceability of requests. 
//This is a simple implementation using Java's built-in UUID 
//class, which generates universally unique identifiers.
//In a production environment, you might want to consider
//using a more robust solution that guarantees uniqueness 
//across distributed systems, such as a Snowflake ID generator
//or a UUID version 1 generator that incorporates timestamp and
//machine information.


// ** used for create order uniquqe id in HtttpServiceEngine

@Service
@Slf4j
public class UniqueIdGenerator {

	public String getUniqueRedId() {
		return UUID.randomUUID().toString();
	}
}
