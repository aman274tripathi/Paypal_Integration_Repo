package com.hulkhiretech.payments.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServicceEngine;
import com.hulkhiretech.payments.paypal.PaypalAuthResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenService {

	private final HttpServicceEngine httpServicceEngine;

	@Value("${paypal.clientId}")
	private String clientId;
	@Value("${paypal.clientSecret}")
	private String clientSecret;

	@Value("${paypal.oauthUrl}")
	private String paypalOAuthUrl;

	private final ObjectMapper objectMapper;
	
	//TODO: replace with a proper redis cache or in-memory cache with expiration handling
	private static String accessToken ;  

	public String getAccessToken() {
		
		if(accessToken != null) {
			log.info("Access token already exists, returning cached token");
			return accessToken;
		}
		
		log.info("Generating access token");

		HttpHeaders ourCustomHeaders = new HttpHeaders();
		ourCustomHeaders.setBasicAuth(clientId, clientSecret);
		ourCustomHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
		body.add(Constant.GRANT_TYPE, Constant.CLIENT_CREDENTIALS);

 		HttpRequest httpRequest = HttpRequest.builder()
 				.httpMethod(HttpMethod.POST)
 				.url(paypalOAuthUrl)
				.httpHeaders(ourCustomHeaders)
				.body(body)
				.build();

		ResponseEntity<String> paypalOAuthResponseJson = httpServicceEngine.makehttpcall(httpRequest);
		log.info("Received response from HttpServicceEngine: {}", paypalOAuthResponseJson);

		try {
			PaypalAuthResponse response = objectMapper.readValue(paypalOAuthResponseJson.getBody(), PaypalAuthResponse.class);

			accessToken = response.getAccessToken();
			log.info("Parsed Access Token: {}", accessToken);
			return accessToken;

		} catch (JsonProcessingException e) {
			log.error("Error parsing JSON response: ", e);
			throw new RuntimeException("Failed to parse JSON response from PayPal OAuth endpoint", e);

		}
	}
}