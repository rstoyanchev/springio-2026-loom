package io.spring.loom.webflux;

import reactor.core.publisher.Mono;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
public class HelloController {

	private final WebClient webClient;

	public HelloController(WebClient webClient) {
		this.webClient = webClient;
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
