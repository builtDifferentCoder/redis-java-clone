import utils.Utils;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Vector;

public class Main extends Thread {
    private static final Vector<Socket> sockets = new Vector<>();
    private static int size = 0;
    private final Utils utils = new Utils();

    //for event loop we are adding our client to a vector
    public synchronized static void addSocket(Socket c) {
        sockets.add(c);
        size++;
    }

    //getting the socket
    public synchronized static Socket getSocket() {
        var c = sockets.getLast();
        sockets.remove(size - 1);
        size--;
        return c;
    }

    public void run() {
        //get the socket
        Socket s = getSocket();
        Redis r = new Redis();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             OutputStream out = s.getOutputStream()) {
            while (true) {
                Vector<String> args = r.readCommand(in);
                if (args == null) {
                    System.out.println("Client disconnected");
                    break;
                } else {
                    var response = r.executeCommand(args);
                    String encodedResponse = utils.encodeResponse(response);
                    out.write(encodedResponse.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = 6379;
        Socket client = null;
        try (ServerSocket socket = new ServerSocket(6379)) {
            socket.setReuseAddress(true);
            while (true) {
                client = socket.accept();
                System.out.println("Connection established on port:" + port);
                addSocket(client);
                Main m = new Main();
                m.start();
            }
        }
    }
}
