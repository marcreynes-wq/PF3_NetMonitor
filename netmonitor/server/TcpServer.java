package netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServer {
    private static final int PORT_TCP = 5000;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private final ExecutorService threadPool;
    private final ServerSocket serverSocket;
    private volatile boolean running = true;

    public TcpServer() throws IOException {
        this.registry = new ClientRegistry();
        this.broadcaster = new UdpBroadcaster(registry);
        this.threadPool = Executors.newCachedThreadPool();
    }

    
    
}
