import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws IOException {
        try (ExecutorService pool = Executors.newCachedThreadPool();
         ServerSocket socket=new ServerSocket();
        ) {
            int port=6379;
            socket.bind(new InetSocketAddress("0.0.0.0",port));
            System.out.println("Server is listening on port:"+port);
            Redis redis=new Redis();
            while(true){
                Socket client=socket.accept();
                try (client){
                    redis.handleConnection(client);
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }

    }
}
