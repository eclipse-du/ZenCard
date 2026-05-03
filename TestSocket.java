import java.net.DatagramSocket;
public class TestSocket {
    public static void main(String[] args) {
        try {
            DatagramSocket socket = new DatagramSocket();
            System.out.println("SUCCESS: Bound UDP socket on port " + socket.getLocalPort());
            socket.close();
        } catch (Exception e) {
            System.err.println("FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
