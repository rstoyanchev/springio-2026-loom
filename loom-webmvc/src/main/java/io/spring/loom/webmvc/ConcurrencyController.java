package io.spring.loom.webmvc;

import java.util.concurrent.Semaphore;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/")
class ConcurrencyController {

	private final RestClient restClient;

	public ConcurrencyController(RestClient.Builder restClientBuilder,
			@Value("${target.server.url}") String targetServerUrl) {
		this.restClient = restClientBuilder.baseUrl(targetServerUrl).build();
	}

	@GetMapping("/concurrency")
	public String concurrency() throws Exception {
		// think fetching GitHub issues for a repository,
		// but you want to fetch pages concurrently
		int maxConcurrency = 2;

		try (var scope = StructuredTaskScope.open(StructuredTaskScope.Joiner.<String>allSuccessfulOrThrow(),
				configuration -> configuration.withThreadFactory(
						maxConcurrencyThreadFactory(maxConcurrency)))) {
			IntStream.range(0, 10)
			         .forEach(i -> scope.fork(() -> fetch("/page/" + i)));

			return scope.join()
			     .map(StructuredTaskScope.Subtask::get)
			     .collect(Collectors.joining(" "));
		}
	}

	private ThreadFactory maxConcurrencyThreadFactory(int n) {
		final Semaphore semaphore = new Semaphore(n);

		return r ->
				Thread.ofVirtual().unstarted(() -> {
					try {
						semaphore.acquire();
						try {
							r.run();
						} finally {
							semaphore.release();
						}
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
						throw new RuntimeException(e);
					}
				});
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}
}
