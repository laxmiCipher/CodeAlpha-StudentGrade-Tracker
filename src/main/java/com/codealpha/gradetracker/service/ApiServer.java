package com.codealpha.gradetracker.service;

import com.codealpha.gradetracker.model.GradeBook;
import com.codealpha.gradetracker.model.Student;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class ApiServer {
    private final GradeBook gradeBook;
    private final GradeService gradeService;
    private final ReportService reportService;
    private final Path webRoot;

    public ApiServer(GradeBook gradeBook, GradeService gradeService, ReportService reportService, String webRootPath) {
        this.gradeBook = gradeBook;
        this.gradeService = gradeService;
        this.reportService = reportService;
        this.webRoot = Paths.get(webRootPath);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/report", this::handleReport);
        server.createContext("/api/students", this::handleStudents);
        server.createContext("/api/scores", this::handleScores);
        server.createContext("/", this::handleStatic);
        server.setExecutor(null);
        server.start();
        System.out.println("✔ Server running at  http://localhost:" + port);
    }

    private void handleReport(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) { methodNotAllowed(ex); return; }
        sendJson(ex, 200, Json.stringify(reportService.buildReport()));
    }

    private void handleStudents(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        try {
            if ("POST".equals(method) && path.equals("/api/students")) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                
                // Extract Name, Attendance, AND Phone Number
                String name = Json.getString(body, "name");
                String attStr = Json.getString(body, "attendance");
                String phone = Json.getString(body, "phone"); 
                
                double attendance = 100.0;
                if (attStr != null && !attStr.isBlank()) {
                    try { attendance = Double.parseDouble(attStr); } catch (Exception ignored) {}
                }
                if (name == null || name.isBlank()) { sendJson(ex, 400, "{\"error\":\"name required\"}"); return; }
                
                Student s = gradeBook.createStudent(name.trim());
                s.setAttendance(attendance);
                
                // Save Phone to Student object
                if (phone != null) {
                    s.setPhone(phone); 
                }
                
                gradeService.save();
                
                // Send back the student data including the phone
                sendJson(ex, 201, "{\"id\":\"" + s.getId() + "\",\"name\":\"" + escape(s.getName()) + "\",\"phone\":\"" + escape(s.getPhone()) + "\"}");
                return;
            }
            if ("DELETE".equals(method) && path.startsWith("/api/students/")) {
                String id = path.substring("/api/students/".length());
                boolean ok = gradeBook.removeById(id);
                gradeService.save();
                sendJson(ex, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"not found\"}");
                return;
            }
            methodNotAllowed(ex);
        } catch (Exception e) {
            sendJson(ex, 500, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    private void handleScores(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { methodNotAllowed(ex); return; }
        try {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String id = Json.getString(body, "id");
            String subject = Json.getString(body, "subject");
            String scoreStr = Json.getString(body, "score");
            if (id == null || scoreStr == null || subject == null) { sendJson(ex, 400, "{\"error\":\"required fields missing\"}"); return; }
            Student s = gradeBook.findById(id).orElse(null);
            if (s == null) { sendJson(ex, 404, "{\"error\":\"student not found\"}"); return; }
            s.addScore(subject, Double.parseDouble(scoreStr));
            gradeService.save();
            sendJson(ex, 200, "{\"ok\":true}");
        } catch (Exception e) {
            sendJson(ex, 400, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = webRoot.resolve(path.substring(1)).normalize();
        if (!file.startsWith(webRoot) || !Files.exists(file)) { sendText(ex, 404, "Not found"); return; }
        byte[] bytes = Files.readAllBytes(file);
        String type = guessType(file.toString());
        ex.getResponseHeaders().add("Content-Type", type);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private String guessType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css"))  return "text/css; charset=utf-8";
        if (name.endsWith(".js"))   return "application/javascript; charset=utf-8";
        return "application/octet-stream";
    }
    private void sendJson(HttpExchange ex, int code, String json) throws IOException { sendText(ex, code, json, "application/json; charset=utf-8"); }
    private void sendText(HttpExchange ex, int code, String body) throws IOException { sendText(ex, code, body, "text/plain; charset=utf-8"); }
    private void sendText(HttpExchange ex, int code, String body, String type) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", type);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
    private void methodNotAllowed(HttpExchange ex) throws IOException { sendJson(ex, 405, "{\"error\":\"method not allowed\"}"); }
    private String escape(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
    
    static class Json {
        static String stringify(Object o) {
            if (o == null) return "null";
            if (o instanceof String s) return "\"" + escape(s) + "\"";
            if (o instanceof Number || o instanceof Boolean) return o.toString();
            if (o instanceof Map<?, ?> m) {
                StringBuilder sb = new StringBuilder("{"); boolean first = true;
                for (Map.Entry<?, ?> e : m.entrySet()) {
                    if (!first) sb.append(','); first = false;
                    sb.append(stringify(e.getKey().toString())).append(':').append(stringify(e.getValue()));
                }
                return sb.append('}').toString();
            }
            if (o instanceof Iterable<?> it) {
                StringBuilder sb = new StringBuilder("["); boolean first = true;
                for (Object v : it) { if (!first) sb.append(','); first = false; sb.append(stringify(v)); }
                return sb.append(']').toString();
            }
            return stringify(o.toString());
        }
        static String getString(String json, String key) {
            String needle = "\"" + key + "\"";
            int k = json.indexOf(needle);
            if (k < 0) return null;
            int colon = json.indexOf(':', k);
            if (colon < 0) return null;
            int q1 = json.indexOf('"', colon + 1);
            if (q1 < 0) return null;
            int q2 = json.indexOf('"', q1 + 1);
            if (q2 < 0) return null;
            return json.substring(q1 + 1, q2);
        }
        static String escape(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r"); }
    }
}