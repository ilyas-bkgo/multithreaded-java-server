import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class WebServer {
    private static final int PORT = 8080;
    private static final int THREAD_POOL_SIZE = 10;
    public static void main(String[] args) {
        System.out.println("Server listening on port" + PORT + "...");
        ExecutorService threadPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        try(ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("java web server is listening on port" + PORT + "...");

            while(true) {
                try {
                    // server pauses until someone connects
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connection established from:" + clientSocket.getRemoteSocketAddress());
                    
                    // hand off the worker thread
                    ClientHandler handler = new ClientHandler(clientSocket);
                    threadPool.submit(handler);

                    //loops reastarts and goes back to waiting at .accept()
                } catch (IOException e) {
                    System.err.println("Failed to accept client connection: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Sever failed to start. Is port " + PORT + "already in use?");
        } 
    }
}
