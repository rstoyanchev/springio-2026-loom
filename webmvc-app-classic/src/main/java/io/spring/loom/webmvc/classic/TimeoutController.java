package io.spring.loom.webmvc.classic;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class TimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final RestClient restClient;

	public TimeoutController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/timeout")
	public String handle() {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			Future<String> future1 = executor.submit(() -> fetch("/fast"));
			Future<String> future2 = executor.submit(() -> fetch("/slow"));
			Instant deadline = Instant.now().plus(TIMEOUT);
			String result1 = future1.get(remainingMillis(deadline), TimeUnit.MILLISECONDS);
			String result2 = future2.get(remainingMillis(deadline), TimeUnit.MILLISECONDS);
			return result1 + " " + result2;
		}
		catch (Exception e) {
			return "Error: " + e;
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

	private long remainingMillis(Instant deadline) {
		return Math.max(0, Duration.between(Instant.now(), deadline).toMillis());
	}

}
