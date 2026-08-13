import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ClientHandler implements Runnable {
    private Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            OutputStream out = clientSocket.getOutputStream();

            String requestLine = in.readLine();
            if (requestLine == null) return;

            String[] requestParts = requestLine.split(" ");
            String method = requestParts[0];
            String path = requestParts[1];

            // Clear remaining request headers
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) break;
            }

            // 1. Keep our dynamic JSON API route intact!
            if (path.startsWith("/api/users/")) {
                String userId = path.substring("/api/users/".length());
                String jsonBody = "{ \"id\": \"" + userId + "\", \"status\": \"active\" }";
                String httpResponse = "HTTP/1.1 200 OK\r\n" +
                                       "Content-Type: application/json\r\n\r\n" + 
                                       jsonBody;
                out.write(httpResponse.getBytes("UTF-8"));
                clientSocket.close();
                return;
            }

            // 2. Map URL path to local file path
            // Default "/" to "/index.html"
            String safePath = path.equals("/") ? "/index.html" : path;
            
            // Construct path to public directory
            Path filePath = Paths.get("public", safePath).normalize();

            // Security check: Prevent Path Traversal attacks (e.g., /../)
            if (!filePath.startsWith(Paths.get("public").toAbsolutePath().normalize()) && 
                !filePath.startsWith(Paths.get("public"))) {
                send404(out);
                clientSocket.close();
                return;
            }

            // 3. Serve file if it exists, otherwise send 404
            if (Files.exists(filePath) && !Files.isDirectory(filePath)) {
                byte[] fileBytes = Files.readAllBytes(filePath);
                
                // Automatically detect MIME type (text/html, text/css, image/png, etc.)
                String contentType = Files.probeContentType(filePath);
                if (contentType == null) {
                    contentType = "application/octet-stream"; // fallback binary type
                }

                String headers = "HTTP/1.1 200 OK\r\n" +
                                 "Content-Type: " + contentType + "\r\n" +
                                 "Content-Length: " + fileBytes.length + "\r\n\r\n";

                out.write(headers.getBytes("UTF-8"));
                out.write(fileBytes); // Write raw file bytes directly to the stream
            } else {
                send404(out);
            }

            clientSocket.close();

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        }
    }

    private void send404(OutputStream out) throws IOException {
        Path errorPage = Paths.get("public", "404.html");
        byte[] bytes = Files.exists(errorPage) ? Files.readAllBytes(errorPage) : "<h1>404 Not Found</h1>".getBytes("UTF-8");

        String headers = "HTTP/1.1 404 Not Found\r\n" +
                         "Content-Type: text/html\r\n" +
                         "Content-Length: " + bytes.length + "\r\n\r\n";
        
        out.write(headers.getBytes("UTF-8"));
        out.write(bytes);
    }
}