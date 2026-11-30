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
    }

    private static class ClientReader implements Runnable {
        @Override
        public void run() {
            byte[] data = new byte[MAX_MESSAGE_LENGTH];
            // If multiple instances are run, we don't want them sharing a port.
            // This makes it unlikely that that will occur.
            try {
                DatagramPacket p = new DatagramPacket(data, data.length);
                while (open) {
                    try {
                        socket.receive(p);
                        System.out.println(new String(p.getData(), 0, p.getLength()));
                    } catch (Exception e) {}
                }
            } catch (Exception e) {}
        }
    }

    private static class ClientWriter implements Runnable {
        @Override
        public void run() {
            Scanner scan = new Scanner(System.in);
            while (open) {
                String message = scan.nextLine();
                byte[] data = message.getBytes();
                try {
                    DatagramPacket p = new DatagramPacket(data, data.length, InetAddress.getLocalHost(), 50000);
                    socket.send(p);
                } catch (Exception e) {}
            }
        }
    }
}