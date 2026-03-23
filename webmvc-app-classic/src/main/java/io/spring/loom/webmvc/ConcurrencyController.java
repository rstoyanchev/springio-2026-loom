package io.spring.loom.webmvc;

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
public class ConcurrencyController {

	private final RestClient restClient;

	public ConcurrencyController(RestClient restClient) {
		this.restClient = restClient;
	}

	@GetMapping("/concurrency")
	public String concurrency() {
		int maxConcurrency = 2;

		try (ExecutorService executor = Executors.newFixedThreadPool(maxConcurrency)) {
			List<Future<String>> futures = IntStream.range(0, 10)
					.mapToObj(i -> executor.submit(() -> fetch("/page/" + i)))
					.toList();

			return futures.stream()
					.map(f -> {
						try {
							return f.get();
						}
						catch (Exception e) {
							throw new RuntimeException(e);
						}
					})
					.collect(Collectors.joining(" "));
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

}
