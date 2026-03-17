package ru.netology.utils;

import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.net.URLEncodedUtils;
import ru.netology.dto.Request;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Утилитный класс для работы с http
 */
public class HttpUtils {
    /**
     * Метод отправки запроса в исходящий буффер
     *
     * @param out         исходящий поток BufferedOutputStream
     * @param status      статус http-ответа
     * @param contentType contentType http-запроса
     * @param body        тело ответа
     * @throws IOException
     */
    public static void sendResponse(BufferedOutputStream out, String status, String contentType, byte[] body) throws IOException {
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), false);
        pw.printf("HTTP/1.1 %s\r\n", status);
        pw.printf("Content-Type: %s\r\n", contentType);
        pw.printf("Content-Length: %d\r\n", body.length);
        pw.print("\r\n");
        pw.flush();
        out.write(body);
        out.flush();
    }

    /**
     * Метод получения query параметра по названию
     *
     * @param request объект типа Request
     * @param name    имя искомого query параметра
     * @return query параметр в виде "name=1"
     */
    public static String getQueryParam(Request request, String name) {
        List<NameValuePair> list = URLEncodedUtils.parse(request.getPath(), StandardCharsets.UTF_8, '?', '&');
        return list.stream()
                .filter(v -> v.getName().equals(name))
                .findFirst()
                .get()
                .toString();
    }

    /**
     * Метод получения всех query параметров запроса
     *
     * @param request объект типа Request
     * @return query параметры в виде списка строк
     */
    public static List<String> getQueryParams(Request request) {
        return URLEncodedUtils.parse(request.getPath(), StandardCharsets.UTF_8, '?', '&')
                .stream()
                .map(Object::toString)
                .filter(v -> v.contains("="))
                .collect(Collectors.toList());
    }

    /**
     * Метод получения path запроса
     *
     * @param request объект типа Request
     * @return path в виде строки
     */
    public static String getPath(Request request) {
        return URLEncodedUtils.parse(request.getPath(), StandardCharsets.UTF_8, '?', '&')
                .stream()
                .findFirst()
                .get()
                .toString();
    }

    /**
     * Метод получения параметров из body запроса
     *
     * @param request объект типа Request
     * @return path в виде строки
     */
    public static String getPostParam(String name, Request request) {
        if (request.getHeaders().get("Content-Type").contains("x-www-form-urlencoded")) {
        List<NameValuePair> list = URLEncodedUtils.parse(request.getBody(), StandardCharsets.UTF_8, '?', '&');
        return list.stream()
                .filter(v -> v.getName().equals(name))
                .findFirst()
                .get()
                .toString();
        }
        return null;
    }

    public static List<String> getPostParams(Request request) {
        if (request.getHeaders().get("Content-Type").contains("x-www-form-urlencoded")) {
            return URLEncodedUtils.parse(request.getBody(), StandardCharsets.UTF_8, '?', '&')
                    .stream()
                    .map(Object::toString)
                    .filter(v -> v.contains("="))
                    .collect(Collectors.toList());
        }
        return null;
    }
}
