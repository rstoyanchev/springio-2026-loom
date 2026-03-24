package io.spring.loom.webmvc.structured;

import java.time.Duration;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@SuppressWarnings("preview")
@RestController
public class GlobalTimeoutController {

	private static final Duration TIMEOUT = Duration.ofSeconds(1);

	private final RestClient restClient;

	public GlobalTimeoutController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/global-timeout")
	public String handle() {
		try (var scope = StructuredTaskScope.open(
				Joiner.awaitAllSuccessfulOrThrow(),
				c -> c.withTimeout(Duration.ofSeconds(1)))) {

			var fastSubtask = scope.fork(() -> fetch("/fast"));
			var slowSubtask = scope.fork(() -> fetch("/slow"));
			scope.join();
			return fastSubtask.get() + " " + slowSubtask.get();
		}
		catch (StructuredTaskScope.TimeoutException ex) {
			return "Timeout Error: " + ex;
		}
		catch (Exception ex) {
			return "Error: " + ex;
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

}
