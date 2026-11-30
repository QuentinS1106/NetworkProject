import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class UDPServer {

    private static ArrayList<Client> clients;
    private static final int MAX_MESSAGE_LENGTH = 100;

    public static void main(String[] args) throws IOException {
        clients = new ArrayList<>();

        System.out.println("Opening");
        DatagramSocket socket = new DatagramSocket(50000);
        // // UDP requires declaring a place to hold the data
        byte[] data = new byte[MAX_MESSAGE_LENGTH];
        DatagramPacket p = new DatagramPacket(data, data.length);
        // socket.receive(p);
        // // This is neccessary to convert the data in the packet to readable things
        // String s = new String(p.getData(), 0, p.getLength());
        // System.out.println(s);

        while (true) { 
            socket.receive(p);
            int port = p.getPort();
            if (!isConnected(port)) {
                clients.add(new Client(port));
            }
            sendToAll(new String(p.getData(), 0, p.getLength()), socket);
        }
    }

    public static boolean isConnected(int port) {
        for (Client c : clients) {
            if (c.getPort() == port) {return true;}
        }
        return false;
    }

    public static void sendToAll(String message, DatagramSocket socket) throws UnknownHostException, IOException {
        byte[] data = message.getBytes();
        for (Client c : clients) {
            DatagramPacket p = new DatagramPacket(data, data.length, InetAddress.getLocalHost(), c.getPort());
            socket.send(p);
        }
    }

    // Represents one of the clients connected to the chatroom
    private static class Client {
        private int port;
        private boolean open;

        public Client(int port) {
            this.port = port;
            open = true;
        }

        public int getPort() {
            return port;
        }

        public boolean isOpen() {
            return open;
        }

        public void close() {
            open = false;
        }
    }
}