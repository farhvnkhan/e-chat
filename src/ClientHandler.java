import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;

/** runs on the srv, 1 thread per person connected */
public class ClientHandler extends Thread {
    private Socket socket;
    private Server server;
    private DataOutputStream out;
    private User user;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void run() {
        try {
            DataInputStream in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            // first send the client the latest ver num
            out.writeUTF(Encryptor.encrypt(new String(Files.readAllBytes(Paths.get("update/version.txt"))).trim()));

            // client replies w/ their name, or "DOWNLOAD" if they need the update
            String name = Encryptor.decrypt(in.readUTF());
            if (name.equals("DOWNLOAD")) {
                byte[] jar = Files.readAllBytes(Paths.get("update/e-chat.jar"));
                out.writeInt(jar.length);
                out.write(jar);
                return;
            }

            String ip = socket.getInetAddress().getHostAddress();
            user = new User(name, ip, CountryLookup.find(ip));   // runs on their own thread so nobody else lags waiting
            if (!server.join(this)) {
                send(new SystemMessage("You are banned"));
                socket.close();
                return;
            }
            while (true) {
                String text = Encryptor.decrypt(in.readUTF());
                if (text.startsWith("/")) {
                    String[] parts = text.split(" ", 2);   // splits "/kick Ali" -> "/kick", "Ali"
                    Command command = server.getCommand(parts[0]);
                    if (command == null) send(new SystemMessage("Unknown command"));
                    else command.execute(this, parts.length > 1 ? parts[1] : "", server);
                } else {
                    server.chat(new ChatMessage(user.getName(), text));
                }
            }
        } catch (Exception e) {
            server.leave(this);   // throws when they close the app or get kicked, so clean up
        }
    }

    public synchronized void send(Message message) {
        try {
            out.writeUTF(Encryptor.encrypt(message.format()));
        } catch (Exception e) {
            // theyre already gone, their thread will remove em
        }
    }

    public void disconnect() {
        try {
            socket.close();
        } catch (IOException e) {
            // prob already closed, whatever
        }
    }
}
