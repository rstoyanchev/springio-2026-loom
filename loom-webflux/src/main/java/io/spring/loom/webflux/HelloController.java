package io.spring.loom.webflux;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
public class HelloController {

	private final WebClient webClient;

	public HelloController(WebClient.Builder webClientBuilder,
			@Value("${mock.server.url}") String mockServerUrl) {
		this.webClient = webClientBuilder.baseUrl(mockServerUrl).build();
	}

	@GetMapping("/hello")
	public Mono<String> hello() {
		Mono<String> helloMono = webClient.get().uri("/hello")
				.retrieve().bodyToMono(String.class);
		Mono<String> worldMono = webClient.get().uri("/world")
				.retrieve().bodyToMono(String.class);
		return Mono.zip(helloMono, worldMono, (h, w) -> h + " " + w);
	}

}
