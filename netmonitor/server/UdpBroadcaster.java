package netmonitor.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.List;


public class UdpBroadcaster {
    private static final int SERVER_UDP_PORT = 6000;
    private final DatagramSocket socket;
    private final ClientRegistry registry;

    public  UdpBroadcaster(ClientRegistry registry) throws SocketException {
        this.registry = registry;
        this.socket = new DatagramSocket(SERVER_UDP_PORT);
        System.out.println("[UDP BROADCAST] Socket UDP actiu al port " + SERVER_UDP_PORT);
    }

    public synchronized void broadcast(String missatge) {
        byte[] data = missatge.getBytes(StandardCharsets.UTF_8);
        List<ClientInfo> targets = registry.obtenirCopiaClients();

        for (ClientInfo client : targets) {
            try {
                 DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    client.getAddress(),
                    client.getUdpPort()
                );
                socket.send(packet);
            } catch (IOException e) {
                System.err.println("[UDP BROADCASTER] Error enviant notificació a " + client + ": " + e.getMessage());
            }
        }
    }
    public void close() { 
        if (socket != null && !socket.isClosed()) {
             socket.close();
        }
    }

}
