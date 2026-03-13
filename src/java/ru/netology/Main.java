package ru.netology;


import ru.netology.server.Server;

public class Main {
    public static void main(String[] args) {
        var server = new Server(8800);
        server.runServer();
    }
}