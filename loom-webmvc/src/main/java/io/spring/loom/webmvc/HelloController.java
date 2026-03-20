package io.spring.loom.webmvc;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class HelloController {

	private final RestClient restClient;

	public HelloController(RestClient.Builder restClientBuilder,
			@Value("${target.server.url}") String targetServerUrl) {
		this.restClient = restClientBuilder.baseUrl(targetServerUrl).build();
	}

	@GetMapping("/hello")
	public String hello() throws Exception {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			Future<String> helloFuture = executor.submit(() -> fetch("/hello"));
			Future<String> worldFuture = executor.submit(() -> fetch("/world"));
			return helloFuture.get() + " " + worldFuture.get();
		}
	}

	@GetMapping("/hello-sc")
	public String helloStructuredConcurrency() throws Exception {
		try (var scope = StructuredTaskScope.open()) {
			var helloSubtask = scope.fork(() -> fetch("/hello"));
			var worldSubtask = scope.fork(() -> fetch("/world"));
			scope.join();
			return helloSubtask.get() + " " + worldSubtask.get();
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

}
