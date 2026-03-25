package io.spring.loom.webmvc.structured;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}


	@Bean
	RestClientCustomizer restClientCustomizer(@Value("${target.server.url}") String targetUrl) {
		return builder -> builder.baseUrl(targetUrl);
	}

}
