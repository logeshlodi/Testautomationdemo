package io.github.logeshlodi.hybrid.practice;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * A tiny web server, started inside the test JVM, that serves the practice pages in
 * {@code src/test/resources/practice-site}.
 *
 * <p>Why: the nopCommerce admin demo this project was built on
 * is behind a bot check, and any public demo can change or go offline. Local pages
 * keep the examples runnable offline and in CI, with the same locators as the live sites
 * (Dec 2026: the OrangeHRM demo and the Tricentis Demo Web Shop, see {@link AppUrls}).
 * It binds to 127.0.0.1 on a free port, so nothing outside the machine can reach it.
 */
public final class PracticeSite {

    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8");

    private static HttpServer server;

    private PracticeSite() {
    }

    /** Full URL of a practice page, e.g. {@code url("travel/login.html")}. Starts the server once. */
    public static synchronized String url(String path) {
        if (server == null) {
            server = start();
        }
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + path;
    }

    private static HttpServer start() {
        try {
            HttpServer http = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            http.createContext("/", PracticeSite::serve);
            // Daemon threads, so the server never keeps the test JVM alive.
            http.setExecutor(Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "practice-site");
                t.setDaemon(true);
                return t;
            }));
            http.start();
            return http;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the practice site", e);
        }
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.endsWith("/")) {
            path += "index.html";
        }
        if (path.contains("..")) {
            send(exchange, 400, "text/plain", "Bad path".getBytes());
            return;
        }
        try (InputStream in = PracticeSite.class.getResourceAsStream("/practice-site" + path)) {
            if (in == null) {
                send(exchange, 404, "text/plain", ("Not found: " + path).getBytes());
                return;
            }
            String ext = path.substring(path.lastIndexOf('.') + 1);
            send(exchange, 200, TYPES.getOrDefault(ext, "application/octet-stream"), in.readAllBytes());
        }
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
