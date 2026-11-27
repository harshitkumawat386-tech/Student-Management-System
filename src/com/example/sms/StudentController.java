package com.example.sms;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class StudentController implements HttpHandler {
    private final StudentManager manager;

    public StudentController(StudentManager manager) {
        this.manager = manager;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (path.equals("/") && method.equals("GET")) {
                sendFile(exchange, "static/index.html", "text/html; charset=UTF-8");
                return;
            }
            if (path.equals("/api/students") && method.equals("GET")) {
                String q = queryParams(exchange.getRequestURI().getRawQuery()).getOrDefault("q", "");
                sendJson(exchange, 200, studentsToJson(q.isBlank() ? manager.all() : manager.search(q)));
                return;
            }
            if (path.equals("/api/students") && method.equals("POST")) {
                Map<String, String> data = formData(exchange);
                Student s = manager.add(data.get("name"), data.get("email"),
                        Integer.valueOf(data.get("age")), data.get("course"),
                        Double.valueOf(data.get("marks")));
                sendJson(exchange, 201, studentToJson(s));
                return;
            }
            if (path.startsWith("/api/students/")) {
                int id = Integer.parseInt(path.substring("/api/students/".length()));
                if (method.equals("PUT")) {
                    Map<String, String> data = formData(exchange);
                    Student s = manager.update(id, data.get("name"), data.get("email"),
                            Integer.valueOf(data.get("age")), data.get("course"),
                            Double.valueOf(data.get("marks")));
                    sendJson(exchange, 200, studentToJson(s));
                    return;
                }
                if (method.equals("DELETE")) {
                    manager.delete(id);
                    sendText(exchange, 204, "");
                    return;
                }
            }
            sendJson(exchange, 404, "{\"message\":\"Not found\"}");
        } catch (InvalidStudentException | NumberFormatException e) {
            sendJson(exchange, 400, "{\"message\":" + quote(e.getMessage() == null
                    ? "Please enter valid values." : e.getMessage()) + "}");
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 404, "{\"message\":" + quote(e.getMessage()) + "}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"message\":" + quote("Server error: " + e.getMessage()) + "}");
        } finally {
            exchange.close();
        }
    }

    private Map<String, String> formData(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return queryParams(body);
    }

    private Map<String, String> queryParams(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    private String studentsToJson(List<Student> students) {
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            if (i > 0) b.append(",");
            b.append(studentToJson(students.get(i)));
        }
        return b.append("]").toString();
    }

    private String studentToJson(Student s) {
        return "{\"id\":" + s.getId() + ",\"name\":" + quote(s.getName())
                + ",\"email\":" + quote(s.getEmail()) + ",\"age\":" + s.getAge()
                + ",\"course\":" + quote(s.getCourse()) + ",\"marks\":" + s.getMarks() + "}";
    }

    private String quote(String value) {
        if (value == null) return "null";
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }

    private void sendFile(HttpExchange ex, String fileName, String contentType) throws IOException {
        byte[] bytes = Files.readAllBytes(Path.of(fileName));
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
    }

    private void sendJson(HttpExchange ex, int status, String body) throws IOException {
        sendText(ex, status, body, "application/json; charset=UTF-8");
    }

    private void sendText(HttpExchange ex, int status, String body) throws IOException {
        sendText(ex, status, body, "text/plain; charset=UTF-8");
    }

    private void sendText(HttpExchange ex, int status, String body, String type) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        if (status == 204) {
            ex.sendResponseHeaders(status, -1);
            return;
        }
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }
}
