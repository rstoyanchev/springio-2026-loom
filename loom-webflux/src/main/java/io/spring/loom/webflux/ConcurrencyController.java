package io.spring.loom.webflux;

import java.util.stream.Collectors;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
public class ConcurrencyController {

	private final WebClient webClient;

	public ConcurrencyController(WebClient.Builder webClientBuilder,
			@Value("${target.server.url}") String targetServerUrl) {
		this.webClient = webClientBuilder.baseUrl(targetServerUrl).build();
	}

	@GetMapping("/concurrency")
	public Mono<String> concurrency() {
		// think fetching GitHub issues for a repository,
		// but you want to fetch pages concurrently
		int maxConcurrency = 2;
		return
				Flux.range(0, 10)
				    .flatMap(i -> fetch("/page/" + i), maxConcurrency)
				    .collect(Collectors.joining(" "));
	}

	private Mono<String> fetch(String uri) {
		return webClient.get().uri(uri).retrieve().bodyToMono(String.class);
	}
}
