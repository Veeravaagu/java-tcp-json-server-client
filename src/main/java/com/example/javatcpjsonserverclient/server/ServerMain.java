package com.example.javatcpjsonserverclient.server;

import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerMain {

    private static final Logger LOGGER = Logger.getLogger(ServerMain.class.getName());

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9090;
        int poolSize = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        TcpJsonServer server = new TcpJsonServer(port, poolSize);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        try {
            server.start();
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "event=server_start_failed port=" + port, exception);
            server.stop();
        }
    }
}
