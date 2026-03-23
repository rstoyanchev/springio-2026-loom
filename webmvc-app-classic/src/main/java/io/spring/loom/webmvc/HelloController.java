package io.spring.loom.webmvc;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class HelloController {

	private final RestClient restClient;

	public HelloController(RestClient restClient) {
		this.restClient = restClient;
	}

	@GetMapping("/hello")
	public String hello() throws Exception {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			Future<String> helloFuture = executor.submit(() -> fetch("/hello"));
			Future<String> worldFuture = executor.submit(() -> fetch("/world"));
			return helloFuture.get() + " " + worldFuture.get();
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

}
