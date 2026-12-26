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

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT_TCP);
            System.out.println("[TCP SERVER] Escoltant al port " + PORT_TCP + "...");

            while(running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    threadPool.execute(new ClientHandler(clientSocket, registry, broadcaster, this));
                } catch (IOException e) {
                    if (!running) {
                        System.out.println("[TCP SERVER] Servidor aturat correctament.");
                        break;
                    }
                    System.err.println("[TCP SERVER] Error acceptant connexió: " + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            System.err.println("[TCP SERVER] Error fatal al servidor: " + e.getMessage());
        } finally {
            stopServer();
        }
    }

    public synchronized void stopServer() {
        if (!running) return;
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}
        broadcaster.close();
        threadPool.shutdownNow();
    }

    public static void main(String[] args) {
        try {
            TcpServer server = new TcpServer();
            server.start();
        } catch (IOException e) {
            System.err.println("No s'ha pogut iniciar NetMonitor Server: " + e.getMessage());
        }
    }
    
}
