package io.spring.loom.mockserver;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

	@GetMapping("/hello")
	public String handleHello() {
		return "Hello";
	}

	@GetMapping("/world")
	public String handleWorld() {
		return "World";
	}

}
