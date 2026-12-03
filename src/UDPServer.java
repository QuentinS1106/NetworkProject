import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UDPServer {

    private static ArrayList<Client> clients;
    private static final int MAX_MESSAGE_LENGTH = 100;
    private static boolean open = true;

    public static void main(String[] args) throws IOException {
        clients = new ArrayList<>();

        System.out.println("Opening");
        DatagramSocket socket = new DatagramSocket(50000);
        // // UDP requires declaring a place to hold the data
        byte[] data = new byte[MAX_MESSAGE_LENGTH];
        DatagramPacket p = new DatagramPacket(data, data.length);

        System.out.println("Type exit to close the chatroom.");

        // Stops program from blocking when closing server.
        socket.setSoTimeout(5000);

        ExecutorService closer = Executors.newCachedThreadPool();
        closer.execute(new ServerCloser());

        while (open) {
            try {
                socket.receive(p);
                int port = p.getPort();
                if (!isConnected(port)) {
                    clients.add(new Client(port));
                }

                
                String message = new String(p.getData(), 0, p.getLength());
                if (message.equals("CLOSE")) {
                    for (Client c : clients) {
                        if (c.getPort() == p.getPort()) {
                            System.out.println("CLOSING PORT " + p.getPort());
                            c.close();
                        }
                    }
                }
                // Don't send initial message or closing message back
                else if (!message.equals("OPEN")) {
                    sendToAll(new String(p.getData(), 0, p.getLength()), socket);
                }
            } catch (SocketTimeoutException e) {}
        }

        closer.shutdown();

        closeAll(socket);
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
            if (isConnected(c.getPort())) {
                DatagramPacket p = new DatagramPacket(data, data.length, InetAddress.getLocalHost(), c.getPort());
                socket.send(p);
            }
        }
    }

    public static void closeAll(DatagramSocket socket) throws UnknownHostException, IOException {
        byte[] data = "CLOSE".getBytes();
        for (Client c : clients) {
            if (isConnected(c.getPort())) {
                DatagramPacket p = new DatagramPacket(data, data.length, InetAddress.getLocalHost(), c.getPort());
                socket.send(p);
                System.out.println("CLOSING PORT " + c.getPort());
                c.close();
            }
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

    private static class ServerCloser implements Runnable {
        @Override
        public void run() {
            while (open) {
                Scanner scan = new Scanner(System.in);
                if (scan.nextLine().equals("exit")) {
                    open = false;
                }
            }
        }
    }
}