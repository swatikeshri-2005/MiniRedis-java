package com.miniredis;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RedisServer {

    private final int port;
    private final CommandHandler handler;

    private final ExecutorService threadPool =
            Executors.newCachedThreadPool();

    public RedisServer(int port, CommandHandler handler) {
        this.port = port;
        this.handler = handler;
    }

    public void start() {

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("================================");
            System.out.println("      MiniRedis Server");
            System.out.println("================================");
            System.out.println("Server running on port: " + port);
            System.out.println("Waiting for clients...");

            while (true) {

                Socket client = serverSocket.accept();

                System.out.println(
                        "Client connected: " +
                        client.getRemoteSocketAddress()
                );

                threadPool.execute(
                        new ClientHandler(client, handler)
                );
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            threadPool.shutdown();
        }
    }
}
