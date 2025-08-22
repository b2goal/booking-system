package util;

import com.jitsu.booking.Application;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.http.HttpResponse;

public class TestServer {
    private static HttpServer server;
    private static int port;

    public static void start() throws IOException, InterruptedException {
        if (server == null) {
            server = Application.createServer(0);
            server.start();
            port = server.getAddress().getPort();
            waitForServerToStart();
            System.out.println("Test server started on port: " + port);
        }
    }


    private static  void waitForServerToStart() throws InterruptedException {
        long startTime = System.currentTimeMillis();
        long timeout = 5000;

        while (System.currentTimeMillis() - startTime < timeout) {
            try {
                HttpResponse<String> response = TestHttpClient.get("/api/health", null);
                if (response.statusCode() == 200) {
                    System.out.println("Server is up and running.");
                    return; // Server is ready, exit the loop.
                }
            } catch (IOException e) {
                // Ignore connection refused errors while server is starting.
            }
            Thread.sleep(100); // Wait a short interval before retrying.
        }
        throw new RuntimeException("Server did not start within the timeout period.");
    }

    public static void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            System.out.println("Test server stopped.");
        }
    }

    public static int getPort() {
        return port;
    }
}
