package io.github.cunninglittlevixen.shout;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShoutServerIT {
    private static ShoutServer server;
    private static HttpClient client;
    private static String baseUrl;

    @BeforeAll
    static void start() throws Exception {
        server = new ShoutServer(0, new WordShouter(new ColorPicker()));
        server.start();
        client = HttpClient.newHttpClient();
        baseUrl = "http://127.0.0.1:" + server.port();
    }

    @AfterAll
    static void stop() {
        server.stop();
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void healthReturnsUp() throws Exception {
        HttpResponse<String> response = get("/health");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"UP\""));
    }

    @Test
    void shoutReturnsWordThreeTimesWithColors() throws Exception {
        HttpResponse<String> response = get("/api/shout?word=bim");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"text\":\"BIMBIMBIM\""));
        assertEquals(9, response.body().split("\"letter\"", -1).length - 1);
    }

    @Test
    void invalidWordReturns400() throws Exception {
        assertEquals(400, get("/api/shout?word=123").statusCode());
    }

    @Test
    void missingWordReturns400() throws Exception {
        assertEquals(400, get("/api/shout").statusCode());
    }

    @Test
    void indexPageIsServed() throws Exception {
        HttpResponse<String> response = get("/");
        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("text/html"));
        assertTrue(response.body().contains("<form"));
    }

    @Test
    void unknownPathReturns404() throws Exception {
        assertEquals(404, get("/nope").statusCode());
    }
}
