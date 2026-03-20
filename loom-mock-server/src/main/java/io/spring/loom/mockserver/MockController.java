package io.spring.loom.mockserver;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MockController {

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
	public String page(@PathVariable("n") int n) {
		return "Page " + n;
	}

}
