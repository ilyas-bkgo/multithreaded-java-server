import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket clientSocket;

    // Constructor
    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
           
            String requestLine = in.readLine();
            if (requestLine == null) return;
            System.out.println("Request: " + requestLine);

            String[] requestParts = requestLine.split(" ");
            String method = requestParts[0];
            String path = requestParts[1];
            
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) {break; }
            }

            String httpResponse;

            if (path.equals("/")) {
                httpResponse = "HTTP/1.1 200 OK\r\n" +
                               "Content-Type: text/html\r\n\r\n" + 
                               "<html><body><h1>Home Page</h1><p>Welcome to the root!</p></body></html>";
                               
            } else if (path.equals("/about")) {
                httpResponse = "HTTP/1.1 200 OK\r\n" +
                               "Content-Type: text/html\r\n\r\n" + 
                               "<html><body><h1>About Us</h1><p>Running on my custom Java server.</p></body></html>";
                               
            } else if (path.startsWith("/api/users/")) {
                String userId = path.substring("/api/users/".length());
                String jsonBody = "{\"id\": \"" + userId + "\", \"status\": \"active\", \"role\": \"developer\" }";
                httpResponse = "HTTP/1.1 200 OK\r\n" +
                               "Content-Type: application/json\r\n\r\n" +
                               jsonBody;
            } else {
                // If it doesn't match "/" or "/about", return a 404 Error!
                httpResponse = "HTTP/1.1 404 Not Found\r\n" +
                               "Content-Type: text/html\r\n\r\n" + 
                               "<html><body><h1>404</h1><p>Oops, page not found.</p></body></html>";
            }

            clientSocket.getOutputStream().write(httpResponse.getBytes("UTF-8"));

            clientSocket.close();

        } catch (IOException e) {
            System.err.println("Error handling client: "+ e.getMessage());
        } 
    }
}