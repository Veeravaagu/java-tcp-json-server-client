package com.example.javatcpjsonserverclient.server;

import com.example.javatcpjsonserverclient.parser.JsonMessageParser;
import com.example.javatcpjsonserverclient.service.RequestHandlerService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TcpJsonServer {

    private static final Logger LOGGER = Logger.getLogger(TcpJsonServer.class.getName());
    private static final int DEFAULT_ACCEPT_TIMEOUT_MILLIS = 1_000;
    private static final int DEFAULT_CLIENT_SOCKET_TIMEOUT_MILLIS = 10_000;

    private final int port;
    private final ExecutorService executorService;
    private final RequestHandlerService requestHandlerService;
    private final JsonMessageParser parser;
    private final int acceptTimeoutMillis;
    private final int clientSocketTimeoutMillis;
    private volatile boolean running;
    private ServerSocket serverSocket;

    public TcpJsonServer(int port, int poolSize) {
        this(
                port,
                Executors.newFixedThreadPool(poolSize),
                new RequestHandlerService(),
                new JsonMessageParser(),
                DEFAULT_ACCEPT_TIMEOUT_MILLIS,
                DEFAULT_CLIENT_SOCKET_TIMEOUT_MILLIS
        );
    }

    public TcpJsonServer(
            int port,
            ExecutorService executorService,
            RequestHandlerService requestHandlerService,
            JsonMessageParser parser,
            int acceptTimeoutMillis,
            int clientSocketTimeoutMillis
    ) {
        this.port = port;
        this.executorService = executorService;
        this.requestHandlerService = requestHandlerService;
        this.parser = parser;
        this.acceptTimeoutMillis = acceptTimeoutMillis;
        this.clientSocketTimeoutMillis = clientSocketTimeoutMillis;
    }

    public void start() throws IOException {
        running = true;
        serverSocket = new ServerSocket(port);
        serverSocket.setSoTimeout(acceptTimeoutMillis);
        LOGGER.info(() -> "event=server_started port=" + getPort() + " poolType=fixed");

        while (running) {
            Socket clientSocket = null;
            try {
                clientSocket = serverSocket.accept();
                clientSocket.setSoTimeout(clientSocketTimeoutMillis);
                executorService.submit(new ClientHandler(clientSocket, requestHandlerService, parser));
            } catch (RejectedExecutionException exception) {
                closeClientSocket(clientSocket);
                LOGGER.log(Level.WARNING, "event=client_rejected port=" + getPort(), exception);
            } catch (SocketTimeoutException ignored) {
                // Periodically wake up to re-check the running flag.
            } catch (IOException exception) {
                closeClientSocket(clientSocket);
                if (running) {
                    LOGGER.log(Level.WARNING, "event=server_accept_error port=" + getPort(), exception);
                }
            }
        }

        LOGGER.info(() -> "event=server_stopped_accept_loop port=" + getPort());
    }

    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException exception) {
                LOGGER.log(Level.WARNING, "event=server_socket_close_failed port=" + getPort(), exception);
            }
        }
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                LOGGER.warning(() -> "event=executor_force_shutdown port=" + getPort());
                executorService.shutdownNow();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "event=executor_shutdown_interrupted port=" + getPort(), exception);
            executorService.shutdownNow();
        }
        LOGGER.info(() -> "event=server_shutdown_complete port=" + getPort());
    }

    public boolean isRunning() {
        return running;
    }

    public int getPort() {
        return serverSocket != null ? serverSocket.getLocalPort() : port;
    }

    private void closeClientSocket(Socket clientSocket) {
        if (clientSocket == null || clientSocket.isClosed()) {
            return;
        }
        try {
            clientSocket.close();
        } catch (IOException exception) {
            LOGGER.log(Level.WARNING, "event=client_socket_close_failed port=" + getPort(), exception);
        }
    }
}
