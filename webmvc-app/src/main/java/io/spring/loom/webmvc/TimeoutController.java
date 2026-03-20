package io.spring.loom.webmvc;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class TimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final RestClient restClient;

	public TimeoutController(RestClient restClient) {
		this.restClient = restClient;
	}

	@GetMapping("/timeout")
	public String timeout() {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			Future<String> fastFuture = executor.submit(() -> fetch("/fast"));
			Future<String> slowFuture = executor.submit(() -> fetch("/slow"));
			Instant deadline = Instant.now().plus(TIMEOUT);
			String fast = fastFuture.get(remainingMillis(deadline), TimeUnit.MILLISECONDS);
			String slow = slowFuture.get(remainingMillis(deadline), TimeUnit.MILLISECONDS);
			return fast + " " + slow;
		}
		catch (TimeoutException e) {
			return "Error: " + e.getMessage();
		}
		catch (Exception e) {
			return "Error: " + e.getMessage();
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

	private long remainingMillis(Instant deadline) {
		return Math.max(0, Duration.between(Instant.now(), deadline).toMillis());
	}

}
