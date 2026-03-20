package io.spring.loom.mockserver;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MockController {

	private final AtomicInteger concurrentRequests = new AtomicInteger();

	@GetMapping("/hello")
	public String hello() {
		return "Hello";
	}

	@GetMapping("/world")
	public String world() {
		return "World";
	}

	@GetMapping("/fast")
	public String fast() {
		return "Fast";
	}

	@GetMapping("/slow")
	public String slow() throws InterruptedException {
		Thread.sleep(2000);
		return "Slow";
	}

	@GetMapping("/page/{n}")
	public ResponseEntity<String> page(@PathVariable("n") int n) {
		try {
			if (concurrentRequests.incrementAndGet() > 2) {
				return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
				                     .body("Exceeded max concurrent requests limit");
			}
			return ResponseEntity.ok("Page " + n);
		}
		finally {
			concurrentRequests.decrementAndGet();
		}
	}

}
