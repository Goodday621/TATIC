package com.tatic.mod;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.InetAddress;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.Enumeration;

public class TaticServer {

    private static final int PORT = 6070;
    private static final String SESSION = UUID.randomUUID().toString().substring(0, 8);
    private static boolean running = false;

    public static void start() {
        if (running) return;
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            server.createContext("/" + SESSION, ex -> serve(ex, TaticUI.getHTML(), "text/html"));
            server.createContext("/" + SESSION + "/cmd", ex -> {
                if (ex.getRequestMethod().equals("OPTIONS")) { cors(ex); return; }
                String body = new String(ex.getRequestBody().readAllBytes());
                TaticController.handleCommand(body);
                serve(ex, "{\"ok\":true}", "application/json");
            });
            server.createContext("/" + SESSION + "/state", ex ->
                serve(ex, TaticController.getState(), "application/json")
            );
            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            running = true;
            TaticMod.LOGGER.info("TATIC server started! Link: " + getLink());
        } catch (Exception e) {
            TaticMod.LOGGER.error("TATIC server failed: " + e.getMessage());
        }
    }

    public static String getLink() {
        return "http://" + getLocalIP() + ":" + PORT + "/" + SESSION;
    }

    static String getLocalIP() {
        try {
            Enumeration<NetworkInterface> nets = NetworkInterface.getNetworkInterfaces();
            while (nets.hasMoreElements()) {
                NetworkInterface ni = nets.nextElement();
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (!addr.isLoopbackAddress() && addr.getHostAddress().contains(".")) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {}
        return "localhost";
    }

    static void serve(HttpExchange ex, String body, String type) throws IOException {
        byte[] bytes = body.getBytes("UTF-8");
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    static void cors(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.sendResponseHeaders(204, -1);
    }
}
