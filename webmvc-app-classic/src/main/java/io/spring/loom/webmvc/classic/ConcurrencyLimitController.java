package io.spring.loom.webmvc.classic;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class ConcurrencyLimitController {

	private final RestClient restClient;

	public ConcurrencyLimitController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/concurrency")
	public String handle() {

		// think fetching GitHub issues concurrently, at most 2 at a time
		int maxConcurrency = 2;

		try (ExecutorService executor = Executors.newFixedThreadPool(maxConcurrency)) {
			List<Future<String>> futures = IntStream.range(0, 10)
					.mapToObj(n -> executor.submit(() -> fetch(n)))
					.toList();

			return futures.stream()
					.map(f -> {
						try {
							return f.get();
						}
						catch (Exception ex) {
							throw new RuntimeException(ex);
						}
					})
					.collect(Collectors.joining(" "));
		}
	}

	private String fetch(int n) {
		return restClient.get().uri("/page/{n}", n).retrieve().body(String.class);
	}

}
