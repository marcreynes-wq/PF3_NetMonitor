package netmonitor.server;

import java.io.BufferedReader; 
import java.io.IOException; 
import java.io.InputStreamReader; 
import java.io.PrintWriter; 
import java.net.InetAddress; 
import java.net.Socket; 
import java.time.LocalTime; 
import java.time.format.DateTimeFormatter;

public class ClientHandler implements Runnable {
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
            
            // Registre en el monitor 
            registry.registrarClient(clientInfo);

            // Notificacions UDP d'entrada 
            broadcaster.broadcast("NEW_CLIENT|" + clientIp + " s'ha connectat"); 
            broadcaster.broadcast("TOTAL|Actualment hi ha " + registry.getTotalClients() + " clients connectats"); 
            
            out.println("OK|Handshake completat");

            // FASE 2: Bucle de comandes TCP 
            String request; 
            while ((request = in.readLine()) != null) { request = request.trim(); 
                if (request.equals("TIME")) { 
                    String now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")); 
                    out.println("TIME|" + now); 
                } else if (request.startsWith("ECHO ")) { 
                    String text = request.substring(5); 
                    out.println("OK"); 
                    broadcaster.broadcast("MSG|" + clientIp + ": " + text); 
                } else if (request.equals("COUNT")) {
                    out.println("CLIENTS|" + registry.getTotalClients()); 
                } else if (request.equals("BYE")) { 
                    out.println("BYE"); break; 
                } else if (request.equals("SHUTDOWN")) { 
                    InetAddress remoteAddr = socket.getInetAddress(); 
                    if (remoteAddr.isLoopbackAddress()) { 
                        out.println("OK|Aturant servidor"); 
                        broadcaster.broadcast("SERVER_DOWN|El servidor s'apaga"); 
                        server.stopServer(); 
                        break; 
                    } else { 
                        out.println("ERROR|Permís denegat"); 
                    } 
                } else { 
                    out.println("ERROR|Comanda desconeguda"); 
                } 
            }

        } catch (IOException e) {
            System.out.println("[CLIENT HANDLER] Connexió tancada o interrompuda per al client " + clientIp);
        } catch (NumberFormatException e) { 
            System.err.println("[CLIENT HANDLER] Port UDP no vàlid rebut en handshake");
        } finally {
            // Neteja garantida en desconnexió normal o abrupta 
            if (clientInfo != null) { 
                registry.eliminarClient(clientInfo); 
                broadcaster.broadcast("CLIENT_LEFT|" + clientIp + " s'ha desconnectat"); 
                broadcaster.broadcast("TOTAL|Actualment hi ha " + registry.getTotalClients() + " clients connectats"); 
            } 
            try { 
                if (!socket.isClosed()) socket.close(); 
            } catch (IOException ignored) {}
        }
    }
    
}
