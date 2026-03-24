package io.spring.loom.webmvc.classic;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class GlobalTimeoutController {

	private final RestClient restClient;

	public GlobalTimeoutController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/global-timeout")
	public String handle() {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			List<Future<String>> futures = executor.invokeAll(
					List.of(() -> fetch("/fast"), () -> fetch("/slow")),
					1, TimeUnit.SECONDS);
			return futures.get(0).get() + " " + futures.get(1).get();
		}
		catch (Exception ex) {
			return "Error: " + ex;
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

}
