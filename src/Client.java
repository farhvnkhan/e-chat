import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.swing.JOptionPane;

/** main chat app that everyone runs */
public class Client {
    private static final String SERVER = "localhost";
    private static final int VERSION = 1;   // bump this b4 pushing an update

    private DataInputStream in;
    private DataOutputStream out;

    public Client(String server, int port) throws IOException {
        Socket socket = new Socket(server, port);
        in = new DataInputStream(socket.getInputStream());
        out = new DataOutputStream(socket.getOutputStream());
    }

    public static void main(String[] args) throws Exception {
        Client client;
        try {
            client = new Client(SERVER, 6001);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Can't reach the chat server.");
            return;
        }
        if (client.updateIfNeeded()) {
            JOptionPane.showMessageDialog(null, "Updated! Start the chat again.");
        } else {
            client.chat();
        }
    }

    /** srv sends latest ver num first. if ours is outdated, grab the new jar */
    private boolean updateIfNeeded() throws Exception {
        if (Integer.parseInt(Encryptor.decrypt(in.readUTF())) <= VERSION) return false;
        send("DOWNLOAD");
        byte[] jar = new byte[in.readInt()];
        in.readFully(jar);
        Files.write(Paths.get("e-chat-new.jar"), jar);   // start.bat swaps it out next launch
        return true;
    }

    private void chat() {
        String name = JOptionPane.showInputDialog("Enter your name:");
        if (name == null || name.trim().isEmpty()) System.exit(0);
        send(name.trim());

        ChatWindow window = new ChatWindow(name.trim(), this);
        try {
            while (true) window.show(Encryptor.decrypt(in.readUTF()));   // keep showing every msg coming from srv
        } catch (Exception e) {
            window.show("* Disconnected");
        }
    }

    public void send(String text) {
        try {
            out.writeUTF(Encryptor.encrypt(text));
        } catch (Exception e) {
            // already dc'd, window handles showing it
        }
    }
}
