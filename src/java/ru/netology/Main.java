package ru.netology;


import ru.netology.server.Server;

public class Main {
    public static void main(String[] args) {
        var server = new Server(8800);
        server.runServer();
    }

//    public static void main(String[] args){
//        final var server = new Server();
//        // код инициализации сервера (из вашего предыдущего ДЗ)
//
//        // добавление хендлеров (обработчиков)
//        server.addHandler("GET", "/messages", new Handler() {
//            public void handle(Request request, BufferedOutputStream responseStream) {
//                // TODO: handlers code
//            }
//        });
//        server.addHandler("POST", "/messages", new Handler() {
//            public void handle(Request request, BufferedOutputStream responseStream) {
//                // TODO: handlers code
//            }
//        });
//
//        server.listen(9999);
//    }
}