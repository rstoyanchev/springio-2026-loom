package io.spring.loom.webflux;

import reactor.core.publisher.Mono;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
public class HelloController {

	private final WebClient webClient;

	public HelloController(WebClient.Builder webClientBuilder,
			@Value("${target.server.url}") String targetServerUrl) {
		this.webClient = webClientBuilder.baseUrl(targetServerUrl).build();
	}

	@GetMapping("/hello")
	public Mono<String> hello() {
		Mono<String> mono1 = fetch("/hello");
		Mono<String> mono2 = fetch("/world");
		return Mono.zip(mono1, mono2, (s1, s2) -> s1 + " " + s2);
	}

	private Mono<String> fetch(String uri) {
		return webClient.get().uri(uri).retrieve().bodyToMono(String.class);
	}

}
