import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {

        int port = 6379;
        try (ServerSocket serverSocket = new ServerSocket(port);
             ExecutorService pool=Executors.newFixedThreadPool(20);
        ) {
            serverSocket.setReuseAddress(true);
            // Wait for connection from client.
            System.out.println("Server is running on port:" + port);
           while(true){
               Socket clientSocket = serverSocket.accept();
               pool.execute(()-> {
                   try {
                       handleClient(clientSocket);
                   } catch (IOException e) {
                       throw new RuntimeException(e);
                   }
               });
           }

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }
    private static void handleClient(Socket client) throws IOException {
        BufferedReader reader=
                new BufferedReader(new InputStreamReader(client.getInputStream()));
        String line;
        while((line=reader.readLine())!=null){
            if(line.equalsIgnoreCase("PING")){
                OutputStream outputStream=client.getOutputStream();
                outputStream.write("+PONG\r\n".getBytes(StandardCharsets.UTF_8));
                outputStream.flush();
            }
        }
    }
}
