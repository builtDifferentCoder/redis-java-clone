import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Main {
  public static void main(String[] args){

        int port = 6379;
        try(ServerSocket serverSocket=new ServerSocket(port)) {
          serverSocket.setReuseAddress(true);
          // Wait for connection from client.
          System.out.println("Server is running on port:"+port);
          Socket clientSocket = serverSocket.accept();
          OutputStream outputStream=clientSocket.getOutputStream();
          outputStream.write("+PONG\r\n".getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
          System.out.println("IOException: " + e.getMessage());
        }
  }
}
