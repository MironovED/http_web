package ru.netology.dto;

import java.util.Map;

public class Request {
    private String method;
    private Map<String,String> headers;
    private String body;

    public Request(String method, Map<String,String> headers, String body) {
        this.method = method;
        this.headers = headers;
        this.body = body;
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
}
