package io.spring.loom.webmvc.structured;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
class ClientConfiguration {

	@Bean
	RestClient restClient(RestClient.Builder builder,
			@Value("${target.server.url}") String targetServerUrl) {
		return builder.baseUrl(targetServerUrl).build();
	}
}
