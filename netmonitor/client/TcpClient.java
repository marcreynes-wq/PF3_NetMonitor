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
            int localUdpPort = socketUdp.getLocalPort();
            System.out.println("[CLIENT] Connectat via TCP a " + SERVER_HOST + ":" + SERVER_PORT_TCP);
            System.out.println("[CLIENT] Port UDP dinàmic assignat: " + localUdpPort);

            // 1. Handshake inicial: UDPPORT <port_udp>
            out.println("UDPPORT " + localUdpPort);
            String handshakeResponse = in.readLine();
            System.out.println("[SERVIDOR] " + handshakeResponse);

            // 2. Llançament del fil d'escolta UDP
            Thread listenerThread = new Thread(new UdpNotificationListener(socketUdp));
            listenerThread.setDaemon(true);
            listenerThread.start();

            // 3. Menú Interactiu TCP
            boolean running = true;
            while (running) {
                mostrarMenu();
                System.out.print("> ");
                String opcio = scanner.nextLine().trim();

                switch (opcio) {
                    case "1" -> {
                        out.println("TIME");
                        System.out.println("[RESPOSTA] " + in.readLine());
                    }
                    case "2" -> {
                        System.out.println("Escriu el missatge a difondre: ");
                        String text = scanner.nextLine();
                        out.println("ECHO " + text);
                        System.out.println("[RESPOSTA] " + in.readLine());
                    }
                    case "3" -> {
                        out.println("COUNT");
                        System.out.println("[RESPOSTA] " + in.readLine());
                    }
                    case "4" -> {
                        out.println("BYE");
                        System.out.println("[RESPOSTA] " + in.readLine());
                        running = false;
                    }
                    case "5" -> {
                        out.println("SHUTDOWN");
                        System.out.println("[RESPOSTA] " + in.readLine());
                        running = false;
                    }
                    default -> System.out.println("Opció no vàlida.");
                }
            }

            // Tancament net del socket UDP per aturar el fil d'escolta
            socketUdp.close();

            
        } catch (IOException e) {
            System.err.println("[CLIENT] Error de connexió: " + e.getMessage());
        }
        System.out.println("[CLIENT] Sessió finalitzada.");
    }

    private static void mostrarMenu() {
        System.out.println("\n--- Menú de Comandes ---");
        System.out.println("1. Consultar Hora (TIME)");
        System.out.println("2. Enviar Missatge Global (ECHO)");
        System.out.println("3. Consultar Total Clients (COUNT)");
        System.out.println("4. Sortir de la Sessió (BYE)");
        System.out.println("5. Aturar Servidor (SHUTDOWN - Només Local)");
    }
}