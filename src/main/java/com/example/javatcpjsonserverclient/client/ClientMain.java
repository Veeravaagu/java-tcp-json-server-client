package com.example.javatcpjsonserverclient.client;

import com.example.javatcpjsonserverclient.model.Request;
import com.example.javatcpjsonserverclient.model.Response;
import com.example.javatcpjsonserverclient.parser.JsonMessageParser;
import com.example.javatcpjsonserverclient.util.JsonMapperFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientMain {

    private static final ObjectMapper OBJECT_MAPPER = JsonMapperFactory.create();
    private static final Logger LOGGER = Logger.getLogger(ClientMain.class.getName());

    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("Usage: ClientMain <host> <port> <type> <requestId> [message]");
            System.exit(1);
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);
        String type = args[2];
        String requestId = args[3];
        String message = args.length > 4 ? args[4] : null;

        try {
            JsonNode payload = buildPayload(type, message);
            Request request = new Request(type, requestId, payload);
            String requestJson = OBJECT_MAPPER.writeValueAsString(request);

            TcpJsonClient client = new TcpJsonClient();
            String responseJson = client.send(host, port, requestJson);

            JsonMessageParser parser = new JsonMessageParser();
            Response response = parser.parseResponse(responseJson);

            System.out.println(parser.toJson(response));
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "event=client_execution_failed host=" + host + " port=" + port, exception);
            System.err.println("Client error: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static JsonNode buildPayload(String type, String message) {
        if ("ping".equals(type)) {
            return OBJECT_MAPPER.createObjectNode();
        }

        return OBJECT_MAPPER.createObjectNode().put("message", message == null ? "" : message);
    }
}
