
package com.miniredis;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class CommandHandler {

    private final InMemoryStore store;

    public CommandHandler(InMemoryStore store) {
        this.store = store;
    }

    public String handle(List<String> args) {

        if (args == null || args.isEmpty()) {
            return error("Empty command");
        }

        String command = args.get(0).toUpperCase(Locale.ROOT);

        switch (command) {

            case "PING":
                if (args.size() > 2) {
                    return error("wrong number of arguments for PING");
                }

                return args.size() == 2
                        ? bulkString(args.get(1))
                        : simpleString("PONG");

            case "SET":
                if (args.size() != 3) {
                    return error("wrong number of arguments for SET");
                }

                store.set(args.get(1), args.get(2));
                return simpleString("OK");

            case "GET":
                if (args.size() != 2) {
                    return error("wrong number of arguments for GET");
                }

                String value = store.get(args.get(1));

                return value == null
                        ? nullBulkString()
                        : bulkString(value);

            case "DEL":
                if (args.size() < 2) {
                    return error("wrong number of arguments for DEL");
                }

                long deleted = 0;

                for (int i = 1; i < args.size(); i++) {
                    if (store.delete(args.get(i))) {
                        deleted++;
                    }
                }

                return integer(deleted);

            case "EXISTS":
                if (args.size() < 2) {
                    return error("wrong number of arguments for EXISTS");
                }

                long count = 0;

                for (int i = 1; i < args.size(); i++) {
                    if (store.exists(args.get(i))) {
                        count++;
                    }
                }

                return integer(count);

            case "EXPIRE":
                if (args.size() != 3) {
                    return error("wrong number of arguments for EXPIRE");
                }

                try {
                    long seconds = Long.parseLong(args.get(2));

                    return integer(
                            store.expire(args.get(1), seconds) ? 1 : 0
                    );

                } catch (NumberFormatException e) {
                    return error("value is not an integer or out of range");
                }

            case "TTL":
                if (args.size() != 2) {
                    return error("wrong number of arguments for TTL");
                }

                return integer(store.ttl(args.get(1)));

            case "FLUSHDB":
                if (args.size() != 1) {
                    return error("wrong number of arguments for FLUSHDB");
                }

                store.flushDB();
                return simpleString("OK");

            default:
                return error("unknown command '" + args.get(0) + "'");
        }
    }

    private String simpleString(String value) {
        return "+" + value + "\r\n";
    }

    private String error(String message) {
        return "-ERR " + message + "\r\n";
    }

    private String integer(long value) {
        return ":" + value + "\r\n";
    }

    private String nullBulkString() {
        return "$-1\r\n";
    }

    private String bulkString(String value) {
        int length = value.getBytes(StandardCharsets.UTF_8).length;

        return "$" + length + "\r\n"
                + value + "\r\n";
    }
}
