package io.spring.loom.webflux;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@EnableWireMock(@ConfigureWireMock(baseUrlProperties = "mock.server.url"))
class TimeoutControllerTests {

	@Autowired
	private WebTestClient webTestClient;

	@BeforeEach
	void setUp() {
		WireMock.stubFor(WireMock.get("/fast").willReturn(WireMock.ok("Fast")));
		WireMock.stubFor(WireMock.get("/slow").willReturn(
				aResponse().withBody("Slow").withFixedDelay(2000)));
	}

	@Test
	void timeoutReturnsError() {
		webTestClient.get().uri("/timeout")
				.exchange()
				.expectStatus().isOk()
				.expectBody(String.class).value(body ->
						assertThat(body).startsWith("Error:"));
	}

	@Test
	void globalTimeoutReturnsError() {
		webTestClient.get().uri("/global-timeout")
				.exchange()
				.expectStatus().isOk()
				.expectBody(String.class).value(body ->
						assertThat(body).startsWith("Error:"));
	}

}
