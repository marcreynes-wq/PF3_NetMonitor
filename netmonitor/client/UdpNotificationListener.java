package netmonitor.client;

import java.net.DatagramSocket;

public class UdpNotificationListener implements Runnable{
    private final DatagramSocket socketUdp;

    public UdpNotificationListener(DatagramSocket socketUdp) {
        this.socketUdp = socketUdp;
    }

    
}
