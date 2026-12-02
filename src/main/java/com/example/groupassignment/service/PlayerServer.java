package com.example.groupassignment.service;

import com.example.groupassignment.util.Assets;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Hosts ONE small HTML page (assets/player.html) on http://127.0.0.1:&lt;random port&gt;.
 *
 * Why? YouTube refuses to play an embedded video when the embedding page has no real origin/referrer
 * (error 153 "video player configuration error"). Loading the page from our own loopback server gives
 * the WebView a proper http origin. The page only contains the YouTube IFrame Player API glue - the
 * video itself is always streamed from YouTube; nothing is stored locally.
 */
public final class PlayerServer {
    private HttpServer server;
    private byte[] page;

    public synchronized void start() throws IOException {
        if (server != null) {
            return;
        }
        page = Assets.bytes("player.html");
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        server.createContext("/", this::handle);
        server.setExecutor(Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "stream-player-server");
            t.setDaemon(true);
            return t;
        }));
        server.start();
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    /** URL of the player page for one YouTube video id. */
    public synchronized String urlFor(String youtubeId) {
        if (server == null) {
            throw new IllegalStateException("Player server not started");
        }
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/player.html?v=" + youtubeId;
    }

    private void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        byte[] body;
        int status;
        String type = "text/html; charset=utf-8";
        if ("/player.html".equals(path) || "/".equals(path)) {
            body = page;
            status = 200;
        } else {
            body = "Not found".getBytes(StandardCharsets.UTF_8);
            status = 404;
            type = "text/plain; charset=utf-8";
        }
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Referrer-Policy", "strict-origin-when-cross-origin");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(body);
        }
    }
}
