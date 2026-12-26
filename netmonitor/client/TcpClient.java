package netmonitor.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramSocket;
import java.net.Socket;
import java.util.Scanner;

public class TcpClient {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT_TCP = 5000;

    public static void main(String[] args) {
        System.out.println("=== CLIENT NETMONITOR ===");

        try (
            Socket socketTcp = new Socket(SERVER_HOST, SERVER_PORT_TCP);
            DatagramSocket socketUdp = new DatagramSocket(); // Port dinàmic lliure
            BufferedReader in = new BufferedReader(new InputStreamReader(socketTcp.getInputStream()));
            PrintWriter out = new PrintWriter(socketTcp.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {
            
        } catch (IOException e) {
            System.err.println("[CLIENT] Error de connexió: " + e.getMessage());
        }
        System.out.println("[CLIENT] Sessió finalitzada.");
    }
}