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

public class Server {
    private final int port;
    private final ExecutorService threadPool = Executors.newFixedThreadPool(64);
    private final Map<String, ConcurrentHashMap<String, Handler>> handlers = new ConcurrentHashMap<>();

    public Server(int port) {
        this.port = port;
    }

    public void addHandler(String method, String path, Handler handler) {
        handlers.computeIfAbsent(method, k -> new ConcurrentHashMap<>()).put(path, handler);
    }

    public void runServer() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (!Thread.currentThread().isInterrupted()) { //Проверяет, был ли этот поток прерван, если false?
                try {
                    Socket socket = serverSocket.accept();
                    threadPool.execute(() -> handleClient(socket)); //выполняет переданную функцию в потоке(это может текущий поток или новый)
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
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedOutputStream out = new BufferedOutputStream(socket.getOutputStream())
        ) {
            // здесь уже начинаем работать непосредственно с объектов dto
            Request request = parseRequest(in);
            if (request == null) {
                sendResponse(out, "404 Not Found", "text/plain", "Bad Request".getBytes(StandardCharsets.UTF_8));
                return;
            }

            Handler handler = handlers
                    .getOrDefault(request.getMethod(), new ConcurrentHashMap<>())
                    .get(request.getPath());

            if (handler != null) {
                handler.handle(request, out);
            } else {
                sendResponse(out, "404 Not Found", "text/plain", "Not Found".getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException e){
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
                int r = in.read(bodyChars, read, contentLength - read);
                if (r == -1) break; // условия завершения цикла вайл
                read += r;
            }
            body = new String(bodyChars, 0, read); //мы копируем именно содержимое боди
        }

        return new Request(method, path, headers, body);
    }

    private void sendResponse(BufferedOutputStream out, String status, String contentType, byte[] body) throws IOException {
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), false);
        pw.printf("HTTP/1.1 %s\r\n", status);
        pw.printf("Content-Type: %s\r\n", contentType);
        pw.printf("Content-Length: %d\r\n", body.length);
        pw.print("\r\n");
        pw.flush();
        out.write(body);
        out.flush();
    }
}
