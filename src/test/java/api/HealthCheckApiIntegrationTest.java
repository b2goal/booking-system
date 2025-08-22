package api;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import util.TestHttpClient;
import util.TestServer;

import java.io.IOException;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HealthCheckApiIntegrationTest {

    @BeforeAll
    void setupAll() throws IOException, InterruptedException {
        TestServer.start();
    }

    @AfterAll
    void tearDownAll() {
        TestServer.stop();
    }

    @Test
    void healthCheck_withGet_shouldReturn200() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.get("/api/health", null);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"ok\""));
    }
    
    @Test
    void healthCheck_withPost_shouldReturn405() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.post("/api/health", "{}", null);
        assertEquals(405, response.statusCode());
    }
}
