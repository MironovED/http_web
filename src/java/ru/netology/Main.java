package ru.netology;


import ru.netology.dto.Request;
import ru.netology.handlers.Handler;
import ru.netology.server.Server;

import java.io.BufferedOutputStream;

public class Main {
    public static void main(String[] args) {
        var server = new Server(8800);
        // добавление хендлеров (обработчиков)
        server.addHandler("GET", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) {
            }
        });
        server.addHandler("POST", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) {
            }
        });
        server.runServer();
    }
}