package ru.netology.dto;

import java.util.Map;

/**
 * ДТО http запроса
 */
public class Request {
    /** Метод http запроса */
    private String method;
    /** Путь http запроса, без query параметров */
    private String path;
    /** Хидеры http запроса */
    private Map<String,String> headers;
    /** Тело http запроса */
    private String body;

    public Request(String method,String path, Map<String,String> headers, String body) {
        this.method = method;
        this.path = path;
        this.headers = headers;
        this.body = body;
    }

    public String getPath() {
        return path;
    }

    public String getMethod() {
        return method;
    }

    public Map<String,String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public void setPath(String path){
        this.path = path;
    }

    @Override
    public String toString() {
        return "Request line: " + method + " " + path + "\r\n"
                + "Body: " + body;
    }
}
