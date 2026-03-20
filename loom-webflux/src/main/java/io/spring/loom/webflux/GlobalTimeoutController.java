package io.spring.loom.webflux;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

import reactor.core.publisher.Mono;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
public class GlobalTimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final WebClient webClient;

	public GlobalTimeoutController(WebClient.Builder webClientBuilder,
			@Value("${target.server.url}") String targetServerUrl) {
		this.webClient = webClientBuilder.baseUrl(targetServerUrl).build();
	}

	@GetMapping("/global-timeout")
	public Mono<String> globalTimeout() {
		return Mono.zip(fetch("/fast"), fetch("/slow"), (s1, s2) -> s1 + " " + s2)
				.timeout(TIMEOUT)
				.onErrorResume(TimeoutException.class, this::handleException);
	}

	private Mono<String> fetch(String uri) {
		return webClient.get().uri(uri).retrieve().bodyToMono(String.class);
	}

	private Mono<String> handleException(TimeoutException e) {
		return Mono.just("Error: " + e.getMessage());
	}

}
