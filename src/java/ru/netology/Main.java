package ru.netology;


import ru.netology.dto.Request;
import ru.netology.handlers.Handler;
import ru.netology.server.Server;
import ru.netology.utils.HttpUtils;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        var server = new Server(8800);

        server.addHandler("GET", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream)  throws IOException {
                PrintWriter pw = new PrintWriter(new OutputStreamWriter(responseStream, StandardCharsets.UTF_8), false);
                pw.printf("HTTP/1.1 %s\r\n", "200");
                pw.printf("Content-Type: %s\r\n", request.getHeaders().get("Content-Type"));
                pw.print("\r\n");
                pw.flush();
                responseStream.flush();
            }
        });
        server.addHandler("POST", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) throws IOException {
                PrintWriter pw = new PrintWriter(new OutputStreamWriter(responseStream, StandardCharsets.UTF_8), false);
                pw.printf("HTTP/1.1 %s\r\n", "200");
                pw.printf("Content-Type: %s\r\n", request.getHeaders().get("Content-Type"));
                pw.print("\r\n");
                pw.flush();
                responseStream.flush();
            }
        });
        server.runServer();
    }
}