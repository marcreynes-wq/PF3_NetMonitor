package netmonitor.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class UdpNotificationListener implements Runnable{
    private final DatagramSocket socketUdp;

    public UdpNotificationListener(DatagramSocket socketUdp) {
        this.socketUdp = socketUdp;
    }

    @Override
    public void run() {
        byte[] buffer = new byte[1024];

        while(!socketUdp.isClosed()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socketUdp.receive(packet);

                String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                System.out.println("\n[ALERTA UDP] " + msg);
                System.out.print("> ");
            } catch (SocketException e) {
                //Tancament net quan es tanca el DatagramSocket des del fil principal
                break;
            } catch (IOException e) {
                if (!socketUdp.isClosed()) {
                    System.err.println("\n[ALERTA UDP] Error de recepció: " + e.getMessage());
                }
            }
        }
    }
}
