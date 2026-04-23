package com.example.javatcpjsonserverclient.client;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.logging.Logger;

public class TcpJsonClient {

    private static final Logger LOGGER = Logger.getLogger(TcpJsonClient.class.getName());
    private static final int DEFAULT_CONNECT_TIMEOUT_MILLIS = 5_000;
    private static final int DEFAULT_READ_TIMEOUT_MILLIS = 10_000;

    private final int connectTimeoutMillis;
    private final int readTimeoutMillis;

    public TcpJsonClient() {
        this(DEFAULT_CONNECT_TIMEOUT_MILLIS, DEFAULT_READ_TIMEOUT_MILLIS);
    }

    public TcpJsonClient(int connectTimeoutMillis, int readTimeoutMillis) {
        this.connectTimeoutMillis = connectTimeoutMillis;
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public String send(String host, int port, String requestJson) throws IOException {
        Objects.requireNonNull(host, "host must not be null");
        Objects.requireNonNull(requestJson, "requestJson must not be null");

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), connectTimeoutMillis);
            socket.setSoTimeout(readTimeoutMillis);
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                LOGGER.info(() -> "event=client_request_sent host=" + host + " port=" + port + " body=" + requestJson);

                writer.write(requestJson);
                writer.newLine();
                writer.flush();
                String response = reader.readLine();
                if (response == null) {
                    throw new IOException("Server closed the connection without returning a response.");
                }
                LOGGER.info(() -> "event=client_response_received host=" + host + " port=" + port + " body=" + response);
                return response;
            }
        }
    }
}
