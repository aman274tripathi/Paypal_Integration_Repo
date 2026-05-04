package com.hulkhiretech.payments.config;

import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {

	  @Bean
	    public RestClient restClient() {

	        // 🔹 Create connection manager (handles connection pooling)
	        PoolingHttpClientConnectionManager connectionManager =
	                new PoolingHttpClientConnectionManager();

	        // 🔹 Max total connections allowed across all APIs
	        connectionManager.setMaxTotal(100);

	        // 🔹 Max connections per single route (per host like PayPal)
	        connectionManager.setDefaultMaxPerRoute(20);

	        // 🔹 Validate connections after inactivity (avoid stale connections)
	        connectionManager.setValidateAfterInactivity(TimeValue.ofSeconds(5));

	        // 🔹 Configure timeouts (very important in production)
	        RequestConfig requestConfig = RequestConfig.custom()
	                .setConnectTimeout(Timeout.ofSeconds(5))      // Max time to establish connection
	                .setResponseTimeout(Timeout.ofSeconds(10))    // Max time waiting for response
	                .build();

	        // 🔹 Build HttpClient with pooling + eviction strategy
	        CloseableHttpClient httpClient = HttpClients.custom()
	                .setConnectionManager(connectionManager)

	                // ✅ Remove expired connections automatically
	                .evictExpiredConnections()

	                // ✅ Remove idle connections (prevents stale connection errors)
	                .evictIdleConnections(TimeValue.ofSeconds(30))

	                // 🔹 Apply timeout configuration
	                .setDefaultRequestConfig(requestConfig)

	                // 🔹 Optional: Keep connection alive for reuse (performance boost)
	                .setKeepAliveStrategy((response, context) -> TimeValue.ofSeconds(20))

	                .build();

	        // 🔹 Bridge Apache HttpClient with Spring RestClient
	        HttpComponentsClientHttpRequestFactory factory =
	                new HttpComponentsClientHttpRequestFactory(httpClient);

	        // 🔹 Build and return RestClient
	        return RestClient.builder()
	                .requestFactory(factory)
	                .build();
	    }
	 
}
