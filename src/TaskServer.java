import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;

public class TaskServer {
    private static TaskManager taskManager = new TaskManager();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // API Endpoints
        server.createContext("/api/tasks", new TasksHandler());
        server.createContext("/api/add", new AddTaskHandler());
        server.createContext("/api/complete", new CompleteTaskHandler());
        server.createContext("/api/delete", new DeleteTaskHandler());

        // Static File Server (Simple implementation)
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // creates a default executor
        System.out.println("Server started on port " + port);
        System.out.println("Open http://localhost:" + port + " in your browser.");
        server.start();
    }

    static class TasksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("GET".equals(t.getRequestMethod())) {
                List<Task> tasks = taskManager.getTasks();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < tasks.size(); i++) {
                    json.append(tasks.get(i).toJson());
                    if (i < tasks.size() - 1) {
                        json.append(",");
                    }
                }
                json.append("]");

                String response = json.toString();
                sendResponse(t, response, 200, "application/json");
            } else {
                sendResponse(t, "Method not allowed", 405, "text/plain");
            }
        }
    }

    static class AddTaskHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = readBody(t);
                // Simple parsing: description=...&priority=...
                String[] parts = body.split("&");
                String description = "";
                String priority = "Medium";

                for (String part : parts) {
                    String[] kv = part.split("=");
                    if (kv.length == 2) {
                        if (kv[0].equals("description"))
                            description = java.net.URLDecoder.decode(kv[1], "UTF-8");
                        if (kv[0].equals("priority"))
                            priority = java.net.URLDecoder.decode(kv[1], "UTF-8");
                    }
                }

                if (!description.isEmpty()) {
                    taskManager.addTask(description, priority);
                    sendResponse(t, "{\"status\":\"success\"}", 200, "application/json");
                } else {
                    sendResponse(t, "{\"status\":\"error\", \"message\":\"Description required\"}", 400,
                            "application/json");
                }
            } else {
                sendResponse(t, "Method not allowed", 405, "text/plain");
            }
        }
    }

    static class CompleteTaskHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = readBody(t); // Expecting index=...
                int index = Integer.parseInt(body.split("=")[1]);
                taskManager.markTaskComplete(index);
                sendResponse(t, "{\"status\":\"success\"}", 200, "application/json");
            }
        }
    }

    static class DeleteTaskHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = readBody(t); // Expecting index=...
                int index = Integer.parseInt(body.split("=")[1]);
                taskManager.deleteTask(index);
                sendResponse(t, "{\"status\":\"success\"}", 200, "application/json");
            }
        }
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String root = "public";
            String uri = t.getRequestURI().getPath();
            if (uri.equals("/"))
                uri = "/index.html";

            File file = new File(root + uri).getCanonicalFile();
            if (!file.isFile()) {
                // Try to find file relative to working directory if running from IDE/different
                // path
                file = new File("TaskMaster/" + root + uri).getCanonicalFile();
            }

            if (file.isFile()) {
                String mime = "text/plain";
                if (uri.endsWith(".html"))
                    mime = "text/html";
                if (uri.endsWith(".css"))
                    mime = "text/css";
                if (uri.endsWith(".js"))
                    mime = "application/javascript";

                t.getResponseHeaders().set("Content-Type", mime);
                t.sendResponseHeaders(200, file.length());
                OutputStream os = t.getResponseBody();
                Files.copy(file.toPath(), os);
                os.close();
            } else {
                String response = "404 (Not Found)\n";
                t.sendResponseHeaders(404, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    private static String readBody(HttpExchange t) throws IOException {
        InputStreamReader isr = new InputStreamReader(t.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        StringBuilder buf = new StringBuilder();
        int b;
        while ((b = br.read()) != -1) {
            buf.append((char) b);
        }
        return buf.toString();
    }

    private static void sendResponse(HttpExchange t, String response, int code, String contentType) throws IOException {
        t.getResponseHeaders().set("Content-Type", contentType);
        // Important: CORS for development if needed (though we are serving from same
        // origin)
        t.sendResponseHeaders(code, response.getBytes(StandardCharsets.UTF_8).length);
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes(StandardCharsets.UTF_8));
        os.close();
    }
}
