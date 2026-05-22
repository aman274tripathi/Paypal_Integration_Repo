package com.hulkhiretech.payments.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class HttpServicceEngine {

	private final RestClient restClient;

	public ResponseEntity<String> makehttpcall(HttpRequest httpRequest) {
		log.info("HttpServicceEngine: making HTTP call to obtain token");

		try {

			ResponseEntity<String> httpResponse = restClient
					.method(httpRequest.getHttpMethod())
					.uri(httpRequest.getUrl())
					.headers(restclientHttpHeaders -> restclientHttpHeaders.addAll(httpRequest.getHttpHeaders()))
					.body(httpRequest.getBody())
					.retrieve()
					.toEntity(String.class);

			log.info("HTTP call successful, response: {}", httpResponse);
			return httpResponse;

			// 4xx 5xx
		} catch (HttpClientErrorException | HttpServerErrorException e) {
			log.error("HTTP error during HTTP call: Status code {}, Response body: {}", e.getStatusCode(),e.getResponseBodyAsString(), e);

			// if server response 503 or 504 thr throw paypalProviderException with error
			// code and message for unable to connect to paypal
			if (e.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE
					|| e.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT){
				
				throw new PaypalProviderException(
						ErrorCodeEnum.UNABLE_TO_CONNECT_TO_PAYPAL.getErrorCode(),
						ErrorCodeEnum.UNABLE_TO_CONNECT_TO_PAYPAL.getErrorMessage(),
						HttpStatus.SERVICE_UNAVAILABLE);
			}

			// create Object of ResponseEntity with errorCode and errorMessage in body and
			// return it
			ResponseEntity<String> errorResponse = ResponseEntity.status(e.getStatusCode())
					.body(e.getResponseBodyAsString());

			return errorResponse; // TODO Return error message for debugging purposes

		} catch (Exception e) {
			log.error("Unexpected error during HTTP call: ", e);

			throw new PaypalProviderException(ErrorCodeEnum.UNABLE_TO_CONNECT_TO_PAYPAL.getErrorCode(),
					ErrorCodeEnum.UNABLE_TO_CONNECT_TO_PAYPAL.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);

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
