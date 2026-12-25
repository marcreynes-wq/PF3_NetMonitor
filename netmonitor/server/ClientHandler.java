package netmonitor.server;

import java.net.Socket;

public class ClientHandler {
    private final Socket socket;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private final TcpServer server;
    private ClientInfo clientInfo;

    public ClientHandler(Socket socket, ClientRegistry registry, UdpBroadcaster broadcaster, TcpServer server){
        this.socket = socket; 
        this.registry = registry; 
        this.broadcaster = broadcaster; 
        this.server = server;

    }
    
}
