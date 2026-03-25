package io.spring.loom.mockserver;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TimeoutController {

	@GetMapping("/fast")
	public String handleFast() {
		return "Fast";
	}

	@GetMapping("/slow")
	public String handleSlow() throws InterruptedException {
		Thread.sleep(2000);
		return "Slow";
	}

}
