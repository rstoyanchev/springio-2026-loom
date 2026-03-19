package io.spring.loom.webflux;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
public class TimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final WebClient webClient;

	public TimeoutController(WebClient.Builder webClientBuilder,
			@Value("${mock.server.url}") String mockServerUrl) {
		this.webClient = webClientBuilder.baseUrl(mockServerUrl).build();
	}

	@GetMapping("/timeout")
	public Mono<String> timeout() {
		Mono<String> fastMono = webClient.get().uri("/fast")
				.retrieve().bodyToMono(String.class)
				.timeout(TIMEOUT);
		Mono<String> slowMono = webClient.get().uri("/slow")
				.retrieve().bodyToMono(String.class)
				.timeout(TIMEOUT);
		return Mono.zip(fastMono, slowMono, (f, s) -> f + " " + s)
				.onErrorResume(TimeoutException.class,
						e -> Mono.just("Error: " + e.getMessage()));
	}

	@GetMapping("/global-timeout")
	public Mono<String> globalTimeout() {
		Mono<String> fastMono = webClient.get().uri("/fast")
				.retrieve().bodyToMono(String.class);
		Mono<String> slowMono = webClient.get().uri("/slow")
				.retrieve().bodyToMono(String.class);
		return Mono.zip(fastMono, slowMono, (f, s) -> f + " " + s)
				.timeout(TIMEOUT)
				.onErrorResume(TimeoutException.class,
						e -> Mono.just("Error: " + e.getMessage()));
	}

}
