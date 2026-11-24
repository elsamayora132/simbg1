package apap.ti._6.simbg_2406353250_be.clients;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

// Server HTTP palsu untuk menguji client tanpa memanggil service MBG lain
final class FakeServer implements AutoCloseable {

    private final HttpServer server;
    final AtomicReference<String> lastApiKey = new AtomicReference<>();
    final AtomicReference<String> lastUri = new AtomicReference<>();

    FakeServer(int status, String body) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            lastApiKey.set(exchange.getRequestHeaders().getFirst("X-API-KEY"));
            lastUri.set(exchange.getRequestURI().toString());
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
    }

    String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    // Alamat yang pasti menolak koneksi (server sudah dimatikan)
    static String deadUrl() throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = s.getAddress().getPort();
        s.stop(0);
        return "http://127.0.0.1:" + port;
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
