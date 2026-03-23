package io.spring.loom.webmvc.structured;

import java.time.Duration;
import java.util.concurrent.StructuredTaskScope;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class GlobalTimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final RestClient restClient;

	public GlobalTimeoutController(RestClient restClient) {
		this.restClient = restClient;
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
