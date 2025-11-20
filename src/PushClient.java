import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;

public class PushClient {
    public static void main(String[] args) throws Exception {
        //Connects to server running on the same machine, port 5000.
        Socket socket = new Socket("localhost", 5000);
        System.out.println("Connected to server.");
        //out: used to send data to server, in: receives data pushed by server
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Runs in background.
        //Receives server messages instantly.
        //Client doesn’t need to send any request.
        Thread serverReader = new Thread(() -> {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println("PUSH from server: " + message);
                }
            } catch (Exception ignored) {}
        });
        serverReader.start();

        // Main thread sends manual messages
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.print("You: ");
            String text = console.readLine();
            out.write(text);
            out.newLine();
            out.flush();
        }
    }
}
