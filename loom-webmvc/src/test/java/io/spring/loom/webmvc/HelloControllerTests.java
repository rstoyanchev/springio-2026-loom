package io.spring.loom.webmvc;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@EnableWireMock(@ConfigureWireMock(baseUrlProperties = "target.server.url"))
class HelloControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		WireMock.stubFor(WireMock.get("/hello").willReturn(WireMock.ok("Hello")));
		WireMock.stubFor(WireMock.get("/world").willReturn(WireMock.ok("World")));
	}

	@Test
	void helloReturnsHelloWorld() throws Exception {
		mockMvc.perform(get("/hello"))
				.andExpect(status().isOk())
				.andExpect(content().string("Hello World"));
	}

	@Test
	void helloStructuredConcurrencyReturnsHelloWorld() throws Exception {
		mockMvc.perform(get("/hello-sc"))
				.andExpect(status().isOk())
				.andExpect(content().string("Hello World"));
	}

}
