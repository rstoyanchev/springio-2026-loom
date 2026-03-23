package io.spring.loom.webflux;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

import reactor.core.publisher.Mono;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
public class GlobalTimeoutController {

	private final WebClient webClient;

	public GlobalTimeoutController(WebClient.Builder builder) {
		this.webClient = builder.build();
	}

	@GetMapping("/global-timeout")
	public Mono<String> handle() {
		return Mono.zip(fetch("/fast"), fetch("/slow"), (s1, s2) -> s1 + " " + s2)
				.timeout(Duration.ofSeconds(1))
				.onErrorResume(TimeoutException.class, ex -> Mono.just(ex.getMessage()));
	}

	private Mono<String> fetch(String uri) {
		return webClient.get().uri(uri).retrieve().bodyToMono(String.class);
	}

}
