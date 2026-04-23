package com.example.javatcpjsonserverclient.server;

import com.example.javatcpjsonserverclient.client.TcpJsonClient;
import com.example.javatcpjsonserverclient.model.Response;
import com.example.javatcpjsonserverclient.parser.JsonMessageParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TcpJsonServerIntegrationTest {

    @Test
    void servesSingleRequestOverTcp() throws Exception {
        TcpJsonServer server = new TcpJsonServer(0, 4);
        CountDownLatch started = new CountDownLatch(1);
        Thread serverThread = new Thread(() -> {
            started.countDown();
            try {
                server.start();
            } catch (IOException exception) {
                if (server.isRunning()) {
                    throw new RuntimeException(exception);
                }
            }
        });
        serverThread.start();

        try {
            assertTrue(started.await(1, TimeUnit.SECONDS));
            waitForPortBinding(server);

            TcpJsonClient client = new TcpJsonClient(2_000, 2_000);
            JsonMessageParser parser = new JsonMessageParser();
            String responseJson = client.send(
                    "127.0.0.1",
                    server.getPort(),
                    "{\"type\":\"ping\",\"requestId\":\"it-1\",\"payload\":{}}"
            );
            Response response = parser.parseResponse(responseJson);

            assertEquals("success", response.getStatus());
            assertEquals("it-1", response.getRequestId());
            assertEquals("pong", response.getData().get("message").asText());
        } finally {
            server.stop();
            serverThread.join(2_000);
        }
    }

    private void waitForPortBinding(TcpJsonServer server) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2_000;
        while (server.getPort() == 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(25L);
        }
        assertTrue(server.getPort() > 0, "Server did not bind to a port in time.");
    }
}
