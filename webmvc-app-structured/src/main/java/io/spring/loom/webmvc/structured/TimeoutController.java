package io.spring.loom.webmvc.structured;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.TimeoutException;

import org.springframework.core.NestedExceptionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@SuppressWarnings("preview")
@RestController
public class TimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final RestClient restClient;

	public TimeoutController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/timeout")
	public String handle() {
		try (var scope = StructuredTaskScope.open()) {
			var task1 = scope.fork(() -> withTimeout(() -> fetch("/fast")));
			var task2 = scope.fork(() -> withTimeout(() -> fetch("/slow")));
			scope.join();
			return task1.get() + " " + task2.get();
		}
		catch (Exception ex) {
			return "Error: " + NestedExceptionUtils.getRootCause(ex);
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

	private <T> T withTimeout(Callable<T> op) throws Exception {
		try (var scope = StructuredTaskScope.open(
				Joiner.awaitAllSuccessfulOrThrow(), c -> c.withTimeout(TIMEOUT))) {

			var subtask = scope.fork(op);
			scope.join();
			return subtask.get();
		}
		catch (StructuredTaskScope.TimeoutException ex) {
			throw new TimeoutException("Timeout");
		}
	}

}
