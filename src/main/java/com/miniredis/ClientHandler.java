package com.miniredis;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final CommandHandler handler;

    public ClientHandler(Socket socket, CommandHandler handler) {
        this.socket = socket;
        this.handler = handler;
    }

    @Override
    public void run() {

        try (
            Socket client = socket;
            InputStream input = client.getInputStream();
            OutputStream output = client.getOutputStream()
        ) {

            while (!client.isClosed()) {

                List<String> command = readCommand(input);

                if (command == null) {
                    break;
                }

                String response = handler.handle(command);

                output.write(response.getBytes(StandardCharsets.UTF_8));
                output.flush();
            }

        } catch (IOException e) {
            System.err.println(
                    "Client connection error: " + e.getMessage()
            );
        }
    }

    private List<String> readCommand(InputStream input)
            throws IOException {

        int firstByte = input.read();

        if (firstByte == -1) {
            return null;
        }

        if (firstByte == '*') {

            int count = Integer.parseInt(readLine(input));

            if (count < 0 || count > 10000) {
                throw new IOException("Invalid array length");
            }

            List<String> args = new ArrayList<>();

            for (int i = 0; i < count; i++) {

                int type = input.read();

                if (type != '$') {
                    throw new IOException(
                            "Expected RESP bulk string"
                    );
                }

                int length = Integer.parseInt(readLine(input));

                if (length < 0 || length > 10_000_000) {
                    throw new IOException("Invalid bulk string length");
                }

                byte[] bytes = readExact(input, length);

                expectCRLF(input);

                args.add(new String(
                        bytes,
                        StandardCharsets.UTF_8
                ));
            }

            return args;
        }

        // Support simple inline commands such as: PING
        ByteArrayOutputStream line = new ByteArrayOutputStream();

        line.write(firstByte);

        while (true) {

            int next = input.read();

            if (next == -1) {
                break;
            }

            if (next == '\n') {
                break;
            }

            if (next != '\r') {
                line.write(next);
            }
        }

        String command = line.toString(StandardCharsets.UTF_8).trim();

        if (command.isEmpty()) {
            return new ArrayList<>();
        }

        return List.of(command.split("\\s+"));
    }

    private String readLine(InputStream input)
            throws IOException {

        ByteArrayOutputStream line = new ByteArrayOutputStream();

        while (true) {

            int b = input.read();

            if (b == -1) {
                throw new IOException("Unexpected end of input");
            }

            if (b == '\r') {

                int next = input.read();

                if (next != '\n') {
                    throw new IOException("Invalid CRLF");
                }

                break;
            }

            line.write(b);
        }

        return line.toString(StandardCharsets.UTF_8);
    }

    private byte[] readExact(InputStream input, int length)
            throws IOException {

        byte[] data = new byte[length];

        int offset = 0;

        while (offset < length) {

            int read = input.read(
                    data,
                    offset,
                    length - offset
            );

            if (read == -1) {
                throw new IOException("Unexpected end of input");
            }

            offset += read;
        }

        return data;
    }

    private void expectCRLF(InputStream input)
            throws IOException {

        int cr = input.read();
        int lf = input.read();

        if (cr != '\r' || lf != '\n') {
            throw new IOException("Invalid bulk string terminator");
        }
    }
}
