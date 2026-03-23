package io.spring.loom.webflux;

import java.util.stream.Collectors;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
public class ConcurrencyLimitController {

	private final WebClient webClient;

	public ConcurrencyLimitController(WebClient.Builder builder) {
		this.webClient = builder.build();
	}

	@GetMapping("/concurrency")
	public Mono<String> handle() {
		// think fetching GitHub issues concurrently
		return Flux.range(0, 10)
				    .flatMap(this::fetch, 2)  // not more than 2 at a time
				    .collect(Collectors.joining(" "));
	}

	private Mono<String> fetch(int n) {
		return webClient.get().uri("/page/{n}", n).retrieve().bodyToMono(String.class);
	}

}
