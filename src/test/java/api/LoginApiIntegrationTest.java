package api;

import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.util.Constants;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import util.TestDatabaseUtil;
import util.TestHttpClient;
import util.TestServer;
import util.TestUtil;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LoginApiIntegrationTest {
    private final String TEST_USERNAME = "apiTestUser";
    private final String TEST_PASSWORD = "apiTestPassword";
    @BeforeAll
    void setupAll() throws IOException, InterruptedException {
        // Create the test user in the database
        new UserDao().createUser(TEST_USERNAME, TEST_PASSWORD, Constants.AppRoles.DRIVER);
        // Start the web server
        TestServer.start();
    }

    @AfterAll
    void tearDownAll() {
        // Stop the web server
        TestServer.stop();
        // Clean up the test user from the database
        TestDatabaseUtil.deleteUsersByNames(List.of(TEST_USERNAME));
    }

    @Test
    void login_shouldReturn200AndToken_forValidCredentials() throws IOException, InterruptedException {
        // Prepare the request
        String requestBody = TestUtil.toJson(Map.of("username", TEST_USERNAME, "password", TEST_PASSWORD));

        // Send the request
        HttpResponse<String> response = TestHttpClient.post("/api/login", requestBody, null);

        // Assert the response
        assertEquals(200, response.statusCode());

        Map<String, String> responseMap = TestUtil.fromJson(response, Map.class);
        assertTrue(responseMap.containsKey("token"), "Response body should contain a token");
    }

    @Test
    void login_shouldReturn401_forInvalidPassword() throws IOException, InterruptedException {
        String requestBody = TestUtil.toJson(Map.of("username", TEST_USERNAME, "password", "wrongPassword"));
        HttpResponse<String> response = TestHttpClient.post("/api/login", requestBody, null);
        assertEquals(401, response.statusCode());
    }

    @Test
    void login_shouldReturn401_forNonExistentUser() throws IOException, InterruptedException {
        String requestBody = TestUtil.toJson(Map.of("username", "nonexistentuser", "password", "password"));
        HttpResponse<String> response = TestHttpClient.post("/api/login", requestBody, null);
        assertEquals(401, response.statusCode());
    }

    @Test
    void login_shouldReturn400_forMissingCredentials() throws IOException, InterruptedException {
        String requestBody = TestUtil.toJson(Map.of("username", TEST_USERNAME)); // Missing password
        HttpResponse<String> response = TestHttpClient.post("/api/login", requestBody, null);
        assertEquals(400, response.statusCode());
    }

    @Test
    void login_shouldReturn405_forGetRequest() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.get("/api/login", null);
        assertEquals(405, response.statusCode());
    }
}
