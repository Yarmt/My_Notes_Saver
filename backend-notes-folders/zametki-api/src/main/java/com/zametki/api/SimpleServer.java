import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class SimpleServer {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Обработчик для /api/user/profile
        server.createContext("/api/user/profile", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String userId = exchange.getRequestHeaders().getFirst("X-User-ID");
                if (userId == null) {
                    userId = "test-user";
                }

                String response = """
                    {
                        "success": true,
                        "message": "Профиль пользователя получен",
                        "data": {
                            "id": "%s",
                            "email": "user@example.com",
                            "fullName": "Пользователь",
                            "createdAt": "2025-12-26"
                        }
                    }
                    """.formatted(userId);

                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "*");

                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        // Обработчик для /api/users/me
        server.createContext("/api/users/me", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String userId = exchange.getRequestHeaders().getFirst("X-User-ID");
                if (userId == null) {
                    userId = "test-user";
                }

                String response = """
                    {
                        "success": true,
                        "message": "Профиль пользователя получен",
                        "data": {
                            "id": "%s",
                            "email": "user@example.com",
                            "fullName": "Пользователь",
                            "createdAt": "2025-12-26"
                        }
                    }
                    """.formatted(userId);

                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "*");

                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        server.start();
        System.out.println("Simple server started on port 8080");
        System.out.println("Available endpoints:");
        System.out.println("  GET /api/user/profile");
        System.out.println("  GET /api/users/me");
    }
}
