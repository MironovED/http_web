package ru.netology.server;

import ru.netology.dto.Request;
import ru.netology.handlers.Handler;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

import static ru.netology.utils.HttpUtils.*;

public class Server {
    private final int port;
    private final ExecutorService threadPool = Executors.newFixedThreadPool(64);
    private final Map<String, ConcurrentHashMap<String, Handler>> handlers;
    private static final Logger logger = Logger.getLogger(Server.class.getName());

    public Server(int port, Map<String, ConcurrentHashMap<String, Handler>> handlers) {
        this.port = port;
        this.handlers = handlers;
    }

    public void runServer() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (!Thread.currentThread().isInterrupted()) { //Проверяет, был ли этот поток прерван, если false?
                try {
                    Socket socket = serverSocket.accept();
                    threadPool.execute(() -> handleClient(socket)); //выполняет переданную функцию в потоке(это может быть текущий поток или новый)
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            threadPool.shutdownNow(); // закрывает все активные задачит в потоке
        }
    }

    private void handleClient(Socket socket) {
        try (
                var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                var out = new BufferedOutputStream(socket.getOutputStream())
        ) {
            Request request = parseRequest(in);
            if (request == null) {
                sendResponse(
                        out,
                        "404 Not Found",
                        "text/plain",
                        "Bad Request".getBytes(StandardCharsets.UTF_8));
                return;
            }
            logger.info(request.toString());
            if (request.getPath().contains("?")) {
                String newPath =  getPath(request);
                request.setPath(newPath); //отделяем query параметры от path
            }

            Handler handler = handlers
                    .getOrDefault(request.getMethod(), new ConcurrentHashMap<>())
                    .get(request.getPath());
            if (handler != null) {
                handler.handle(request, out);
            } else {
                sendResponse(
                        out,
                        "404 Not Found",
                        "text/plain",
                        "Not Found".getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
                logger.info("Выполнили обработку запроса, закрыли текущий поток");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private Request parseRequest(BufferedReader in) throws IOException {
        String requestLine = in.readLine();
        if (requestLine == null || requestLine.isEmpty()) return null;

        String[] parts = requestLine.split(" ");
        if (parts.length < 2) return null;

        String method = parts[0];
        String path = parts[1];

        Map<String, String> headers = new ConcurrentHashMap<>(); // пустая мапа с размером 16
        String headerLine;
        int contentLength = 0;

        while ((headerLine = in.readLine()) != null && !headerLine.isEmpty()) { // читаем следующую строку - начинаются хидеры
            String[] headerParts = headerLine.split(":", 2);
            if (headerParts.length == 2) {
                String headerName = headerParts[0].trim();
                String headerValue = headerParts[1].trim();
                headers.put(headerName, headerValue);
                if ("Content-Length".equalsIgnoreCase(headerName)) { // проверяем размер тела, если передали
                    try {
                        contentLength = Integer.parseInt(headerValue); //парсим и кладем в локальную переменную
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        String body = null; // тут уже работаем с телом запроса, если он пришел
        if (contentLength > 0) {
            char[] bodyChars = new char[contentLength]; //создаем массив символов размером длины Content-Length
            int read = 0;
            while (read < contentLength) {
                int r = in.read(bodyChars, read, contentLength - read); // Body начинается после \r\n\r\n
                if (r == -1) break; // условия завершения цикла вайл
                read += r;
            }
            body = new String(bodyChars, 0, read); //мы копируем именно содержимое боди
        }

        return new Request(method, path, headers, body);
    }
}
