package com.hulkhiretech.payments.service;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpServicceEngine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenService {
    
	private final HttpServicceEngine httpServicceEngine;

	public String getAccessToken() {
		log.info("Generating access token");

		String httpResponse = httpServicceEngine.makehttpcall();
		log.info("Received response from HttpServicceEngine: {}", httpResponse);
		
		//TODO: implement actual token parsing logic here, for now we return the raw HTTP response
		return "simulated-access-token-" + httpResponse; // Placeholder return value, replace with actual token parsing logic
	}

}