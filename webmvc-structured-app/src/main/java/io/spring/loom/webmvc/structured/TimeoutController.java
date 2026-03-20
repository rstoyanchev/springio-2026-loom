package io.spring.loom.webmvc.structured;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.StructuredTaskScope;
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

	@GetMapping("/timeout-sc")
	public String timeoutSc() {
		try (var scope = StructuredTaskScope.open()) {
			var fastSubtask = scope.fork(() -> withTimeout(() -> fetch("/fast")));
			var slowSubtask = scope.fork(() -> withTimeout(() -> fetch("/slow")));
			scope.join();
			return fastSubtask.get() + " " + slowSubtask.get();
		}
		catch (Exception e) {
			return "Error: " + unwrapMessage(e);
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

	private <T> T withTimeout(Callable<T> op) throws Exception {
		try (var scope = StructuredTaskScope.open(
				StructuredTaskScope.Joiner.awaitAllSuccessfulOrThrow(),
				cf -> cf.withTimeout(TIMEOUT))) {
			var subtask = scope.fork(op);
			scope.join();
			return subtask.get();
		}
		catch (StructuredTaskScope.TimeoutException e) {
			throw new TimeoutException("Timeout");
		}
	}

	private String unwrapMessage(Exception e) {
		Throwable cause = e;
		while (cause.getCause() != null) {
			cause = cause.getCause();
		}
		return cause.getMessage();
	}

}
