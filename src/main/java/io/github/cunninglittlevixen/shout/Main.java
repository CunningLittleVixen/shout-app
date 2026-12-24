package io.github.cunninglittlevixen.shout;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        ShoutServer server = new ShoutServer(port, new WordShouter(new ColorPicker()));
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
        System.out.println("Shout app started on port " + port);
    }
}
