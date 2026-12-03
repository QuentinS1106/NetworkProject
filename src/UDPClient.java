import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UDPClient {

    private static boolean open = true;
    private static final int MAX_MESSAGE_LENGTH = 100;
    private static int port;
    private static DatagramSocket socket;

    public static void main(String[] args) throws UnknownHostException, IOException {
        port = 50001 + ((int) (Math.random() * 1000));
        socket = new DatagramSocket(port);
        ExecutorService client = Executors.newCachedThreadPool();
        client.execute(new ClientReader());
        client.execute(new ClientWriter());
        client.shutdown();
    }

    private static class ClientReader implements Runnable {
        @Override
        public void run() {
            byte[] data = new byte[MAX_MESSAGE_LENGTH];
            try {
                // Stops the reader from blocking when closing
                socket.setSoTimeout(5000);
            } catch (SocketException e) {
                System.out.println(e);
            }
            // If multiple instances are run, we don't want them sharing a port.
            // This makes it unlikely that that will occur.
            try {
                DatagramPacket p = new DatagramPacket(data, data.length);
                while (open) {
                    try {
                        socket.receive(p);

                        String message = new String(p.getData(), 0, p.getLength());
                        if (message.equals("CLOSE")) {
                            open = false;
                            System.out.println("The server has closed. Press enter to exit.\n");
                        } else {
                            System.out.println(message);
                            System.out.println();
                        }
                    } catch (Exception e) {}
                }
            } catch (Exception e) {}
        }
    }

    private static class ClientWriter implements Runnable {
        @Override
        public void run() {
            Scanner scan = new Scanner(System.in);
            System.out.println("Please enter a name.");
            String name = scan.nextLine();
            
            // Send a message to the server to announce this client's existence.
            try {
                byte [] firstData = "OPEN".getBytes();
                DatagramPacket firstP = new DatagramPacket(firstData, firstData.length, InetAddress.getLocalHost(), 50000);
                socket.send(firstP);
                System.out.println("\nType a chat message, or type exit to exit.\n");
            } catch (Exception e) {
                System.out.println(e);
            }

            while (open) {
                String message = scan.nextLine();
                message = name + ">>> " + message;
                byte[] data = message.getBytes();
                try {
                    // Close on exit
                    if (message.equals(name + ">>> " + "exit")) {
                        data = "CLOSE".getBytes();
                        open = false;
                    }
                    DatagramPacket p = new DatagramPacket(data, data.length, InetAddress.getLocalHost(), 50000);
                    socket.send(p);
                } catch (Exception e) {
                    System.out.println(e);
                }
            }
        }
    }
}