import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PushServer {

    public static void main(String[] args) throws Exception {
        //Creates a dynamic thread pool that can grow depending on how many clients connect.
        ExecutorService threadPool = Executors.newCachedThreadPool();
        //Creates a server socket listening on TCP port 5000.
        ServerSocket server = new ServerSocket(5000);
        //Shows server is running.
        System.out.println("Server started on port 5000...");
        //Infinite loop that accepts clients
        while (true) {
            Socket clientSocket = server.accept(); //blocks until a client connects.
            System.out.println("Client connected: " + clientSocket); //Prints connection info
            //Submits a new runnable to handle the client in a separate thread
            threadPool.submit(() -> handleClient(clientSocket));
        }
    }

    private static void handleClient(Socket clientSocket) {
        try(
                //out is used to send messages to the client.
                //in is used to read messages coming from the client.
                BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))
                ) {
            /*
            Creates a separate thread for reading messages from the client.
            If client sends something, it prints it.
            Does not block the main push loop.
             */
            Thread clientReader = new Thread(() -> {
                try {
                    String message;
                    while((message = in.readLine()) != null) {
                        System.out.println("Client says: " + message);
                    }
                }
                catch (IOException e) {}
            });
            clientReader.start();

            /*
            Every 2 seconds the server constructs a message.
            Writes it to client.
            Flushes to ensure immediate delivery.
             */
            while(true) {
                String pushMessage = "Server PUSH at " + LocalTime.now();
                out.write(pushMessage);
                out.newLine();
                out.flush();
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            //If the client disconnects, this is printed.
            System.out.println("Client disconnected");
        }
    }

}
