package io.github.cunninglittlevixen.shout;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ShoutServer {
    private static final String JSON = "application/json; charset=utf-8";

    private final HttpServer server;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final WordShouter shouter;

    public ShoutServer(int port, WordShouter shouter) throws IOException {
        this.shouter = shouter;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handleIndex);
        server.createContext("/api/shout", this::handleShout);
        server.createContext("/health", this::handleHealth);
        server.setExecutor(executor);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
        executor.shutdown();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    private void handleIndex(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            send(ex, 404, JSON, "{\"error\":\"not found\"}".getBytes(StandardCharsets.UTF_8));
            return;
        }
        try (InputStream in = ShoutServer.class.getResourceAsStream("/static/index.html")) {
            send(ex, 200, "text/html; charset=utf-8", in.readAllBytes());
        }
    }

    private void handleHealth(HttpExchange ex) throws IOException {
        send(ex, 200, JSON, "{\"status\":\"UP\"}".getBytes(StandardCharsets.UTF_8));
    }

    private void handleShout(HttpExchange ex) throws IOException {
        String word = queryParam(ex.getRequestURI().getRawQuery(), "word");
        try {
            List<ColoredLetter> letters = shouter.shout(word);
            send(ex, 200, JSON, toJson(word, letters).getBytes(StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            String body = "{\"error\":\"" + e.getMessage() + "\"}";
            send(ex, 400, JSON, body.getBytes(StandardCharsets.UTF_8));
        }
    }

    static String queryParam(String rawQuery, String name) {
        if (rawQuery == null) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq >= 0 ? pair.substring(0, eq) : pair;
            if (key.equals(name)) {
                String value = eq >= 0 ? pair.substring(eq + 1) : "";
                return URLDecoder.decode(value, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static String toJson(String word, List<ColoredLetter> letters) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"word\":\"").append(word)
                .append("\",\"text\":\"").append(WordShouter.plainText(letters))
                .append("\",\"letters\":[");
        for (int i = 0; i < letters.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            ColoredLetter l = letters.get(i);
            sb.append("{\"letter\":\"").append(l.letter())
                    .append("\",\"color\":\"").append(l.color()).append("\"}");
        }
        return sb.append("]}").toString();
    }

    private static void send(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }
}