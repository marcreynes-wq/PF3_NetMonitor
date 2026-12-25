package netmonitor.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;


public class UdpBroadcaster {
    private static final int SERVER_UDP_PORT = 6000;
    private final DatagramSocket socket;
    private final ClientRegistry registry;

    public  UdpBroadcaster(ClientRegistry registry) throws SocketException {
        this.registry = registry;
        this.socket = new DatagramSocket(SERVER_UDP_PORT);
        System.out.println("[UDP BROADCAST] Socket UDP actiu al port " + SERVER_UDP_PORT);
    }

    


}
