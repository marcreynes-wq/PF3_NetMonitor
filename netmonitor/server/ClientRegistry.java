package netmonitor.server;

import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {
    private final List<ClientInfo> clients = new ArrayList<>();

    public synchronized void registrarClient(ClientInfo info) {
        if (!clients.contains(info)) {
            clients.add(info);
            System.out.println("[REGISTRE] Client registrat: " + info);
        }
    }

    public synchronized void eliminarClient(ClientInfo info) {
        if (clients.remove(info)) {
            System.out.println("[REGISTRE] Client eliminat: " + info);
        }
    }

    public synchronized int getTotalClients() {
        return clients.size();
    }

    /**
     * Retorna una còpia defensiva de la llista de clients.
     * Permet a UdpBroadcaster iterar i enviar paquets per xarxa sense mantenir
     * el bloqueig sobre el monitor, evitant bloquejos i ConcurrentModificationException.
     */
    public synchronized List<ClientInfo> obtenirCopiaClients() {
        return new ArrayList<>(clients);
    }

}
