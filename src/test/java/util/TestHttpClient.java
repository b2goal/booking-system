package util;

import com.jitsu.booking.util.Constants;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TestHttpClient {
    private static final HttpClient client = HttpClient.newHttpClient();
    private static String getBaseUrl() {
        return "http://localhost:" + TestServer.getPort();
    }

    public static HttpResponse<String> post(String path, String jsonBody, String token) throws IOException, InterruptedException {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(getBaseUrl() + path))
                .header(Constants.Http.HEADER_CONTENT_TYPE, "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody));

        addAuthHeader(requestBuilder, token);
        return client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
    }

    public static HttpResponse<String> get(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(getBaseUrl() + path))
                .GET();

        addAuthHeader(requestBuilder, token);
        return client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
    }

    public static HttpResponse<String> put(String path, String jsonBody, String token) throws IOException, InterruptedException {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(getBaseUrl() + path))
                .header(Constants.Http.HEADER_CONTENT_TYPE, "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody));
        
        addAuthHeader(requestBuilder, token);
        return client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
    }

    public static HttpResponse<String> delete(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(getBaseUrl() + path))
                .DELETE();
        
        addAuthHeader(requestBuilder, token);
        return client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static void addAuthHeader(HttpRequest.Builder builder, String token) {
        if (token != null && !token.isEmpty()) {
            builder.header(Constants.Http.HEADER_AUTHORIZATION, Constants.Http.BEARER_PREFIX + token);
        }
    }
}
