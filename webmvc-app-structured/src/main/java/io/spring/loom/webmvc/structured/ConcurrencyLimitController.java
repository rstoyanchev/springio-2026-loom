package io.spring.loom.webmvc.structured;

import java.util.concurrent.Semaphore;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.ThreadFactory;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@SuppressWarnings("preview")
@RestController
public class ConcurrencyLimitController {

	private final RestClient restClient;

	public ConcurrencyLimitController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/concurrency")
	public String handle() throws Exception {

		// think fetching GitHub issues concurrently, at most 2 at a time
		int maxConcurrency = 2;

		try (var scope = StructuredTaskScope.open(
				Joiner.<String>allSuccessfulOrThrow(),
				c -> c.withThreadFactory(threadFactory(maxConcurrency)))) {

			IntStream.range(0, 10).forEach(i -> scope.fork(() -> fetch(i)));

			return scope.join()
			     .map(StructuredTaskScope.Subtask::get)
			     .collect(Collectors.joining(" "));
		}
	}

	private ThreadFactory threadFactory(int n) {
		return runnable ->
				Thread.ofVirtual().unstarted(() -> {
					final Semaphore semaphore = new Semaphore(n);
					try {
						semaphore.acquire();
						try {
							runnable.run();
						} finally {
							semaphore.release();
						}
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
						throw new RuntimeException(e);
					}
				});
	}

	private String fetch(int n) {
		return restClient.get().uri("/page/{n}", n).retrieve().body(String.class);
	}

}
