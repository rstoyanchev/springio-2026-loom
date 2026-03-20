package io.spring.loom.webmvc;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class GlobalTimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final RestClient restClient;

	public GlobalTimeoutController(RestClient.Builder restClientBuilder,
			@Value("${target.server.url}") String targetServerUrl) {
		this.restClient = restClientBuilder.baseUrl(targetServerUrl).build();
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

}
