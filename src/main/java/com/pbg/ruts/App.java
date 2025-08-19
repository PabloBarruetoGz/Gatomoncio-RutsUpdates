package com.pbg.ruts;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;

public class App {
    public static void main(String[] args) throws Exception {
        final int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "3000"));
        final String allowedOrigin = System.getenv().getOrDefault("ALLOWED_ORIGIN", "*");

        // Iniciar pool a Oracle
        OracleDb.init();

        // HttpServer nativo
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/ruts", new RutsHandler(allowedOrigin));
        server.createContext("/", new StaticFileHandler(Path.of("web"), allowedOrigin));

        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Servidor en http://localhost:" + port);
        System.out.println("Frontend: http://localhost:" + port + "/");
    }
}
