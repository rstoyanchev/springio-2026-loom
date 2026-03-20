package io.spring.loom.webmvc.structured;

import java.util.concurrent.StructuredTaskScope;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class HelloController {

	private final RestClient restClient;

	public HelloController(RestClient restClient) {
		this.restClient = restClient;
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
