package com.pbg.ruts;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.io.IOException;
import java.io.OutputStream;

public class RutsHandler implements HttpHandler {
    private final String allowedOrigin;

    public RutsHandler(String allowedOrigin) {
        this.allowedOrigin = allowedOrigin;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        addCors(ex);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            return;
        }
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, JsonUtil.message("Method Not Allowed"));
            return;
        }

        try {
            var query = ex.getRequestURI().getRawQuery();
            String q = null;
            int limit = 50;

            if (query != null) {
                for (String kv : query.split("&")) {
                    String[] parts = kv.split("=", 2);
                    String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                    String val = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
                    if ("q".equals(key)) q = val;
                    if ("limit".equals(key)) {
                        try { limit = Math.min(Math.max(Integer.parseInt(val), 1), 1000); }
                        catch (NumberFormatException ignored) {}
                    }
                }
            }

            String patternUpper = (q == null || q.isBlank()) ? null : q.toUpperCase();
            List<String> ruts = OracleDb.queryRuts(patternUpper, limit);

            JsonObject resp = new JsonObject();
            resp.addProperty("count", ruts.size());
            JsonArray arr = new JsonArray();
            for (String rut : ruts) arr.add(rut);
            resp.add("ruts", arr);

            sendJson(ex, 200, resp);
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(ex, 500, JsonUtil.error("DB_QUERY_FAILED", e.getMessage()));
        }
    }

    private void addCors(HttpExchange ex) {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", allowedOrigin);
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private void sendJson(HttpExchange ex, int code, JsonObject body) throws IOException {
        byte[] bytes = JsonUtil.stringify(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
}
