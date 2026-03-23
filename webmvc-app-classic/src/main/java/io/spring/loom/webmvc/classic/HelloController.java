package io.spring.loom.webmvc.classic;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class HelloController {

	private final RestClient restClient;

	public HelloController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/hello")
	public String handle() throws Exception {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			Future<String> future1 = executor.submit(() -> fetch("/hello"));
			Future<String> future2 = executor.submit(() -> fetch("/world"));
			return future1.get() + " " + future2.get();
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

}
