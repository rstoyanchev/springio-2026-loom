package io.spring.loom.webmvc;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@EnableWireMock(@ConfigureWireMock(baseUrlProperties = "mock.server.url"))
class TimeoutControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		WireMock.stubFor(WireMock.get("/fast").willReturn(WireMock.ok("Fast")));
		WireMock.stubFor(WireMock.get("/slow").willReturn(
				aResponse().withBody("Slow").withFixedDelay(2000)));
	}

	@Test
	void timeoutReturnsError() throws Exception {
		mockMvc.perform(get("/timeout"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.startsWith("Error:")));
	}

	@Test
	void timeoutScReturnsError() throws Exception {
		mockMvc.perform(get("/timeout-sc"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.startsWith("Error:")));
	}

	@Test
	void globalTimeoutReturnsError() throws Exception {
		mockMvc.perform(get("/global-timeout"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.startsWith("Error:")));
	}

	@Test
	void globalTimeoutScReturnsError() throws Exception {
		mockMvc.perform(get("/global-timeout-sc"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.startsWith("Error:")));
	}

}
