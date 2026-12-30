package egovframework.com.hello.web;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {
        "otel.traces.exporter=none", "otel.metrics.exporter=none", "otel.logs.exporter=none"
})
@AutoConfigureRestTestClient
@ActiveProfiles("k8s")
@TestPropertySource(properties = "FORCE_ERROR=false")
class HelloControllerTest {

    private static final String PATH = "/a/b/c/hello";

    @Test
    void returnsGreeting(@Autowired RestTestClient client) {
        client.get().uri(PATH).exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Hello from EgovFramework!");
    }

    @Nested
    @TestPropertySource(properties = "FORCE_ERROR=true")
    class ForcedError {

        @Test
        void returnsServerError(@Autowired RestTestClient client) {
            client.get().uri(PATH).exchange()
                    .expectStatus().isEqualTo(500)
                    .expectBody()
                    .jsonPath("$.status").isEqualTo(500)
                    .jsonPath("$.path").isEqualTo(PATH);
        }
    }
}
