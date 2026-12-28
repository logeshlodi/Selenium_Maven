package io.github.logeshlodi.selenium.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Serves the pages in src/test/resources/site on {@code http://127.0.0.1:<free port>/}.
 *
 * <p>Why a local site: public demo sites go offline, change their HTML, add bot checks or rate
 * limits, and need the internet. The original example used Guru99's Mercury Tours demo; such
 * sites come and go. A site that ships with the tests behaves the same on every laptop and CI
 * run. It uses the JDK's built-in HTTP server, so there is no extra dependency.
 *
 * <p>Files under {@code /downloads/} (and {@code /classic/downloads/}) are sent as attachments,
 * so the browser downloads them. A missing page gets a small "404 Not Found" page, as a real
 * server sends. {@code /basic_auth} asks for HTTP Basic Authentication (user {@code admin},
 * password {@code admin}, the public demo values of the-internet.herokuapp.com), for the classic
 * {@code HttpBasicAuthenticationExample}. {@code /classic/theinternet/status_codes/<code>} answers
 * with that status code (200, 301, 404, 500), like the-internet's page of the same name, for the
 * classic {@code BrokenLinksImagesExample}. Open {@code site.url("")} in a browser to see the
 * list of practice pages.
 */
public final class PracticeSite implements AutoCloseable {

    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "txt", "text/plain; charset=utf-8",
            "csv", "text/csv; charset=utf-8",
            "png", "image/png",
            "svg", "image/svg+xml",
            "pdf", "application/pdf",
            "json", "application/json; charset=utf-8",
            "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    /** "admin:admin" in Base64, the demo login of the basic authentication page. */
    private static final String BASIC_AUTH = "Basic YWRtaW46YWRtaW4=";

    private final HttpServer server;

    private PracticeSite(HttpServer server) {
        this.server = server;
    }

    /** Starts the server on a free port (port 0 lets the OS choose, so runs never clash). */
    public static PracticeSite start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", PracticeSite::serve);
            server.createContext("/basic_auth", PracticeSite::basicAuth);
            server.createContext("/classic/theinternet/status_codes/", PracticeSite::statusCode);
            server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            server.start();
            return new PracticeSite(server);
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the practice site", e);
        }
    }

    /** Full URL of a page, for example {@code url("login.html")}. */
    public String url(String page) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + page;
    }

    /**
     * The same page on {@code http://localhost:<port>/}. WebAuthn (passkeys, topic 24) refuses an
     * IP address as the site's identity, so that topic opens its page by name instead.
     */
    public String localhostUrl(String page) {
        return "http://localhost:" + server.getAddress().getPort() + "/" + page;
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        try (exchange; InputStream page = path.contains("..") ? null
                : PracticeSite.class.getResourceAsStream("/site" + path)) {
            if (page == null) {
                send(exchange, 404, "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">"
                        + "<title>404 Not Found</title></head><body><h1>Not Found</h1>"
                        + "<p>The requested page was not found on this server.</p></body></html>");
                return;
            }
            byte[] body = page.readAllBytes();
            String extension = path.substring(path.lastIndexOf('.') + 1);
            exchange.getResponseHeaders().set("Content-Type", TYPES.getOrDefault(extension, "application/octet-stream"));
            if (path.startsWith("/downloads/") || path.startsWith("/classic/downloads/")) {
                String fileName = path.substring(path.lastIndexOf('/') + 1);
                exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            }
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }

    private static void basicAuth(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (BASIC_AUTH.equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
                send(exchange, 200, "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">"
                        + "<title>Basic Auth</title></head><body><h3>Basic Auth</h3>"
                        + "<p>Congratulations! You must have the proper credentials.</p></body></html>");
            } else {
                exchange.getResponseHeaders().set("WWW-Authenticate", "Basic realm=\"Practice site\"");
                send(exchange, 401, "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">"
                        + "<title>401 Unauthorized</title></head><body><p>Not authorized</p></body></html>");
            }
        }
    }

    /** {@code .../status_codes/301} answers 301 (a redirect back to the list), any other number with that status. */
    private static void statusCode(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            int status;
            try {
                status = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            } catch (NumberFormatException e) {
                status = 404;
            }
            if (status < 200 || status > 599) {
                status = 404;
            }
            if (status >= 300 && status < 400) {
                exchange.getResponseHeaders().set("Location", "/classic/theinternet/status_codes.html");
            }
            send(exchange, status, "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">"
                    + "<title>Status Codes</title></head><body><p>This page returned a " + status
                    + " status code.</p></body></html>");
        }
    }

    private static void send(HttpExchange exchange, int status, String html) throws IOException {
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
