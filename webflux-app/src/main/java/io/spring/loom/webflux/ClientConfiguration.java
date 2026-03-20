package io.spring.loom.webflux;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
class ClientConfiguration {

	@Bean
	WebClient webClient(WebClient.Builder builder,
			@Value("${target.server.url}") String targetServerUrl) {
		return builder.baseUrl(targetServerUrl).build();
	}
}
