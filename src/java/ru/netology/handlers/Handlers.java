package ru.netology.handlers;

import ru.netology.dto.Request;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Класс для добавления обработчиков http запроса
 */
public class Handlers {
    /** Обработчики запроса */
    private final Map<String, ConcurrentHashMap<String, Handler>> handlers = new ConcurrentHashMap<>();

    public Handlers() {
        addHandlers();
    }

    public Map<String, ConcurrentHashMap<String, Handler>> getHandlers(){
        return handlers;
    }

    /**
     * Метод добавления обработчика
     * @param method      метод http запроса
     * @param path        путь без query параметров
     * @param handler     функциональный интерфейс
     */
    private void addHandler(String method, String path, Handler handler) {
        handlers.computeIfAbsent(method, k -> new ConcurrentHashMap<>()).put(path, handler);
    }

    /**
     * Метод добавления обработчиков, добавляются при загрузке классов
     */
    private void addHandlers() {
        addHandler("GET", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream)  throws IOException {
                PrintWriter pw = new PrintWriter(new OutputStreamWriter(responseStream, StandardCharsets.UTF_8), false);
                pw.printf("HTTP/1.1 %s\r\n", "200");
                pw.printf("Content-Type: %s\r\n", request.getHeaders().get("Content-Type"));
                pw.print("\r\n");
                pw.flush();
                responseStream.flush();
            }
        });

        addHandler("POST", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) throws IOException {
                PrintWriter pw = new PrintWriter(new OutputStreamWriter(responseStream, StandardCharsets.UTF_8), false);
                pw.printf("HTTP/1.1 %s\r\n", "200");
                pw.printf("Content-Type: %s\r\n", request.getHeaders().get("Content-Type"));
                pw.print("\r\n");
                pw.flush();
                responseStream.flush();
            }
        });

        addHandler("POST", "/", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) throws IOException {
                PrintWriter pw = new PrintWriter(new OutputStreamWriter(responseStream, StandardCharsets.UTF_8), false);
                pw.printf("HTTP/1.1 %s\r\n", "200");
                pw.printf("Content-Type: %s\r\n", request.getHeaders().get("Content-Type"));
                pw.print("\r\n");
                pw.flush();
                responseStream.flush();
            }
        });

    }
}
