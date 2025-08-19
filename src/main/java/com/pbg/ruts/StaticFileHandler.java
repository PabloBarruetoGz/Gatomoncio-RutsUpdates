package com.pbg.ruts;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class StaticFileHandler implements HttpHandler {
    private final Path root;
    private final String allowedOrigin;

    public StaticFileHandler(Path root, String allowedOrigin) {
        this.root = root.toAbsolutePath().normalize();
        this.allowedOrigin = allowedOrigin;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", allowedOrigin);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            return;
        }

        String p = ex.getRequestURI().getPath();
        if (p.equals("/")) p = "/index.html";
        Path target = root.resolve("." + p).normalize();

        if (!target.startsWith(root) || !Files.exists(target) || Files.isDirectory(target)) {
            byte[] notFound = "<h1>404</h1>".getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(notFound); }
            return;
        }

        String mime = guessMime(p);
        byte[] bytes = Files.readAllBytes(target);
        ex.getResponseHeaders().add("Content-Type", mime);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private String guessMime(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css"))  return "text/css; charset=utf-8";
        if (path.endsWith(".js"))   return "application/javascript; charset=utf-8";
        if (path.endsWith(".json")) return "application/json; charset=utf-8";
        return "application/octet-stream";
    }
}
