package com.library;

import java.net.InetSocketAddress;

import com.library.common.config.Config;
//import com.library.common.db.DBInitializer;
import com.library.common.http.Router;
import com.sun.net.httpserver.HttpServer;

public class App {
    public static void main(String[] args) {
        try {
            // Load configuration values
            String host = Config.get("server.host", "localhost");
            int port = Config.getInt("server.port", 8080);

            // Initialize database
            //DBInitializer.initialize();

            // Create HTTP server
            HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);

            // Register routes
            Router.registerRoutes(server);

            server.start();

            System.out.println("Starting server at http://" + host + ":" + port);
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
