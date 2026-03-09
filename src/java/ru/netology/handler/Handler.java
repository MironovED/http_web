package ru.netology.handler;

import ru.netology.dto.Request;

import java.io.BufferedOutputStream;

@FunctionalInterface
public interface Handler {

    void handler(Request request, BufferedOutputStream responseStream);

}
