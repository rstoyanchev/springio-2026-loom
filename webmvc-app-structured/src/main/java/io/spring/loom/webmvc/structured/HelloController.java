package io.spring.loom.webmvc.structured;

import java.util.concurrent.StructuredTaskScope;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@SuppressWarnings("preview")
@RestController
public class HelloController {

	private final RestClient restClient;

	public HelloController(RestClient.Builder builder) {
		this.restClient = builder.build();
	}

	@GetMapping("/hello")
	public String handle() throws Exception {
		try (var scope = StructuredTaskScope.open()) {
			var task1 = scope.fork(() -> fetch("/hello"));
			var task2 = scope.fork(() -> fetch("/world"));
			scope.join();
			return task1.get() + " " + task2.get();
		}
	}

	private String fetch(String path) {
		return restClient.get().uri(path).retrieve().body(String.class);
	}

}
