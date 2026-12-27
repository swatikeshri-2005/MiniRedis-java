package com.miniredis; 

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        InMemoryStore store = new InMemoryStore();
        CommandHandler handler = new CommandHandler(store);

        RedisServer server = new RedisServer(6379, handler);
        server.start();
    }
}