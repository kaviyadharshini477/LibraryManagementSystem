import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class LibraryServer {

    static ArrayList<String[]> books = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", new HomeHandler());
        server.createContext("/add", new AddHandler());
        server.createContext("/delete", new DeleteHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Server started at http://localhost:8080");
    }

    static class HomeHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            StringBuilder response = new StringBuilder();

            response.append("""
                <html>
                <head>
                <title>Library Management</title>
                <style>
                    body { font-family: Arial; background:#f4f4f4; text-align:center; }
                    .box { background:white; padding:20px; width:400px; margin:50px auto; 
                           border-radius:10px; box-shadow:0 0 10px gray; }
                    input { margin:5px; padding:8px; width:90%; }
                    button { padding:8px 15px; background:#4CAF50; color:white; border:none; }
                    a { color:red; }
                </style>
                </head>
                <body>
                <div class='box'>
                <h2>Library Management</h2>

                <form method='post' action='/add'>
                    <input type='text' name='title' placeholder='Book Title' required><br>
                    <input type='text' name='author' placeholder='Author Name' required><br>
                    <button type='submit'>Add Book</button>
                </form>

                <hr>
                <h3>Book List</h3>
            """);

            for (int i = 0; i < books.size(); i++) {
                response.append("<p>")
                        .append(books.get(i)[0])
                        .append(" - ")
                        .append(books.get(i)[1])
                        .append(" <a href='/delete?id=")
                        .append(i)
                        .append("'>Delete</a></p>");
            }

            response.append("""
                </div>
                </body>
                </html>
            """);

            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.toString().getBytes());
            os.close();
        }
    }

    static class AddHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            if ("post".equalsIgnoreCase(exchange.getRequestMethod())) {

                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                BufferedReader br = new BufferedReader(isr);
                String data = br.readLine();

                String[] pairs = data.split("&");
                String title = URLDecoder.decode(pairs[0].split("=")[1], "UTF-8");
                String author = URLDecoder.decode(pairs[1].split("=")[1], "UTF-8");

                books.add(new String[]{title, author});
            }

            exchange.getResponseHeaders().add("Location", "/");
            exchange.sendResponseHeaders(302, -1);
        }
    }

    static class DeleteHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            String query = exchange.getRequestURI().getQuery();
            int id = Integer.parseInt(query.split("=")[1]);

            if (id >= 0 && id < books.size()) {
                books.remove(id);
            }

            exchange.getResponseHeaders().add("Location", "/");
            exchange.sendResponseHeaders(302, -1);
        }
    }
}
