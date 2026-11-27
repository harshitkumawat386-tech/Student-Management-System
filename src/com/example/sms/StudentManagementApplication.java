package com.example.sms;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class StudentManagementApplication {
    public static void main(String[] args) throws Exception {
        StudentManager manager = new StudentManager();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", new StudentController(manager));
        // A thread pool allows the server to handle more than one request.
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Student Management System is running.");
        System.out.println("Open http://localhost:8080 in your browser.");
    }
}
