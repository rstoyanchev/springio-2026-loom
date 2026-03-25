package io.spring.loom.mockserver;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.TOO_MANY_REQUESTS;

@RestController
public class ConcurrencyLimitController {

	private final AtomicInteger concurrentRequests = new AtomicInteger();

	@GetMapping("/page/{number}")
	public ResponseEntity<String> handle(@PathVariable int number) {
		try {
			return concurrentRequests.incrementAndGet() > 2 ?
					ResponseEntity.status(TOO_MANY_REQUESTS).body("Exceeded concurrent requests limit") :
					ResponseEntity.ok("Page " + number);
		}
		finally {
			concurrentRequests.decrementAndGet();
		}
	}

}
