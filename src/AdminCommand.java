import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;

/** /admin pw : gives u admin if the pw hash matches whats in admin.txt */
public class AdminCommand implements Command {

    public void execute(ClientHandler sender, String password, Server server) throws Exception {
        String savedHash = new String(Files.readAllBytes(Paths.get("admin.txt"))).trim();
        if (MessageDigest.isEqual(hash(password).getBytes("UTF-8"), savedHash.getBytes("UTF-8"))) {   // constant time compare
            User user = sender.getUser();
            sender.setUser(new Admin(user.getName(), user.getIp(), user.getCountry()));
            sender.send(new SystemMessage("You are now admin"));
        } else {
            sender.send(new SystemMessage("Wrong password"));
        }
    }

    /** turns text into sha-256 hex so we never save the actual pw (staying safe fr) */
    private String hash(String text) throws Exception {
        byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));
        String hex = "";
        for (byte b : bytes) hex += String.format("%02x", b);
        return hex;
    }
}
