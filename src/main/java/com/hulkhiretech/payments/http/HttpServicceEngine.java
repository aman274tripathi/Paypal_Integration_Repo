package com.hulkhiretech.payments.http;


import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Component
@Slf4j
@RequiredArgsConstructor
public class HttpServicceEngine {

	private final RestClient restClient;

	public String makehttpcall(HttpRequest httpRequest) {
		log.info("HttpServicceEngine: making HTTP call to obtain token");



		try {

			String httpResponse = restClient.method(httpRequest.getHttpMethod())
					.uri(httpRequest.getUrl())
					.headers( restclientHttpHeaders -> 	restclientHttpHeaders.addAll(httpRequest.getHttpHeaders()))
					.body(httpRequest.getBody())
					.retrieve()
					.body(String.class);

			log.info("HTTP call successful, response: {}", httpResponse);
			return httpResponse;

		}catch (Exception e) {
			
			log.error("Error during HTTP call: ", e);
			return e.getMessage(); // Return error message for debugging purposes
		}

	}
}






//		## code repleace by lambda function 

//		Consumer<HttpHeaders> headerConsumer = new Consumer<HttpHeaders>() {
//			@Override
//			public void accept(HttpHeaders restclientHttpHeaders) {
//		restclientHttpHeaders.addAll(ourCustomHeaders);
//			
//			}
//		}; 
//		
