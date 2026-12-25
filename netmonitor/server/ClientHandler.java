package netmonitor.server;

import java.io.BufferedReader; 
import java.io.IOException; 
import java.io.InputStreamReader; 
import java.io.PrintWriter; 
import java.net.InetAddress; 
import java.net.Socket; 
import java.time.LocalTime; 
import java.time.format.DateTimeFormatter;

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

    @Override
    public void run() {
        String clientIp = socket.getInetAddress().getHostAddress();

        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream())); 
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ){
            // FASE 1: Handshake (Lectura de UDPPORT
            String lineHandshake = in.readLine(); 
            if (lineHandshake == null || !lineHandshake.startsWith("UDPPORT ")) { 
                out.println("ERROR|Handshake UDPPORT requerit"); 
                return; 
            }
            int udpPort = Integer.parseInt(lineHandshake.substring(8).trim()); 
            clientInfo = new ClientInfo(socket.getInetAddress(), udpPort); 
            
            // Registre en el monitor registry.registrarClient(clientInfo); 
            // Notificacions UDP d'entrada 
            broadcaster.broadcast("NEW\_CLIENT|" + clientIp + " s'ha connectat"); 
            broadcaster.broadcast("TOTAL|Actualment hi ha " + registry.getTotalClients() + " clients connectats"); 
            
            out.println("OK|Handshake completat");
        }
    }
    
}
