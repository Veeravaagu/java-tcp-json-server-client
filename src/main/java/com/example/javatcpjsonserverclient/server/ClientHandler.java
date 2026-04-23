package com.example.javatcpjsonserverclient.server;

import com.example.javatcpjsonserverclient.model.Response;
import com.example.javatcpjsonserverclient.parser.JsonMessageParser;
import com.example.javatcpjsonserverclient.service.RequestHandlerService;
import com.example.javatcpjsonserverclient.util.CloseableUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientHandler implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName());

    private final Socket socket;
    private final RequestHandlerService requestHandlerService;
    private final JsonMessageParser parser;

    public ClientHandler(Socket socket, RequestHandlerService requestHandlerService, JsonMessageParser parser) {
        this.socket = socket;
        this.requestHandlerService = requestHandlerService;
        this.parser = parser;
    }

    @Override
    public void run() {
        BufferedReader reader = null;
        BufferedWriter writer = null;
        String clientAddress = socket.getRemoteSocketAddress() != null ? socket.getRemoteSocketAddress().toString() : "unknown";

        try {
            LOGGER.info(() -> "event=client_connected client=" + clientAddress);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                String requestLine = line;
                LOGGER.info(() -> "event=request_received client=" + clientAddress + " body=" + requestLine);
                Response response = requestHandlerService.handle(line);
                writer.write(parser.toJson(response));
                writer.newLine();
                writer.flush();
            }
        } catch (SocketTimeoutException exception) {
            LOGGER.log(Level.INFO, "event=client_timeout client=" + clientAddress, exception);
        } catch (SocketException exception) {
            LOGGER.log(Level.INFO, "event=client_socket_closed client=" + clientAddress, exception);
        } catch (IOException exception) {
            LOGGER.log(Level.WARNING, "event=client_connection_error client=" + clientAddress, exception);
        } finally {
            CloseableUtils.closeQuietly(reader, LOGGER, "client_reader");
            CloseableUtils.closeQuietly(writer, LOGGER, "client_writer");
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException exception) {
                LOGGER.log(Level.WARNING, "event=resource_close_failed resource=client_socket client=" + clientAddress, exception);
            }
            LOGGER.info(() -> "event=client_disconnected client=" + clientAddress);
        }
    }
}
