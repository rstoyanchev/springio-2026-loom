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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@EnableWireMock(@ConfigureWireMock(baseUrlProperties = "target.server.url"))
class HelloControllerTests {

	@Autowired
	private WebTestClient webTestClient;

	@BeforeEach
	void setUp() {
		WireMock.stubFor(WireMock.get("/hello").willReturn(WireMock.ok("Hello")));
		WireMock.stubFor(WireMock.get("/world").willReturn(WireMock.ok("World")));
	}

	@Test
	void helloReturnsHelloWorld() {
		webTestClient.get().uri("/hello")
				.exchange()
				.expectStatus().isOk()
				.expectBody(String.class).isEqualTo("Hello World");
	}

}
