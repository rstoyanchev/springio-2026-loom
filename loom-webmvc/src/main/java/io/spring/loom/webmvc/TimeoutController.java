package io.spring.loom.webmvc;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class TimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final RestClient restClient;

	public TimeoutController(RestClient.Builder restClientBuilder,
			@Value("${mock.server.url}") String mockServerUrl) {
		this.restClient = restClientBuilder.baseUrl(mockServerUrl).build();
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

	@GetMapping("/timeout-sc")
	public String timeoutSc() {
		try (var scope = StructuredTaskScope.open()) {
			var fastSubtask = scope.fork(() -> fetchWithDeadline("/fast"));
			var slowSubtask = scope.fork(() -> fetchWithDeadline("/slow"));
			scope.join();
			return fastSubtask.get() + " " + slowSubtask.get();
		}
		catch (Exception e) {
			return "Error: " + unwrapMessage(e);
		}
	}

	@GetMapping("/global-timeout")
	public String globalTimeout() {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			List<Future<String>> futures = executor.invokeAll(
					List.<Callable<String>>of(() -> fetch("/fast"), () -> fetch("/slow")),
					TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
			return futures.get(0).get() + " " + futures.get(1).get();
		}
		catch (Exception e) {
			return "Error: " + e.getMessage();
		}
	}

	@GetMapping("/global-timeout-sc")
	public String globalTimeoutSc() {
		try (var scope = StructuredTaskScope.open(
				StructuredTaskScope.Joiner.awaitAllSuccessfulOrThrow(),
				cf -> cf.withTimeout(TIMEOUT))) {
			var fastSubtask = scope.fork(() -> fetch("/fast"));
			var slowSubtask = scope.fork(() -> fetch("/slow"));
			scope.join();
			return fastSubtask.get() + " " + slowSubtask.get();
		}
		catch (StructuredTaskScope.TimeoutException e) {
			return "Error: " + e.getMessage();
		}
		catch (Exception e) {
			return "Error: " + e.getMessage();
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

	private String fetchWithDeadline(String path) {
		try (var scope = StructuredTaskScope.open(
				StructuredTaskScope.Joiner.awaitAllSuccessfulOrThrow(),
				cf -> cf.withTimeout(TIMEOUT))) {
			var subtask = scope.fork(() -> fetch(path));
			scope.join();
			return subtask.get();
		}
		catch (StructuredTaskScope.TimeoutException e) {
			throw new RuntimeException("Timeout fetching " + path, e);
		}
		catch (Exception e) {
			throw new RuntimeException("Failed fetching " + path, e);
		}
	}

	private long remainingMillis(Instant deadline) {
		return Math.max(0, Duration.between(Instant.now(), deadline).toMillis());
	}

	private String unwrapMessage(Exception e) {
		Throwable cause = e;
		while (cause.getCause() != null) {
			cause = cause.getCause();
		}
		return cause.getMessage();
	}

}
