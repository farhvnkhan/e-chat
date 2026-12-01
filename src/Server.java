import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.HashMap;

/** the srv: tracks whos online & blasts every msg out to everyone */
public class Server {
    private ArrayList<ClientHandler> online = new ArrayList<>();
    private ArrayList<String> banned = new ArrayList<>();   // banned names & ips
    private HashMap<String, Command> commands = new HashMap<>();
    private ArrayList<Message> history = new ArrayList<>();   // keeps last 50 msgs so late joiners arent lost

    public Server() {
        commands.put("/who", new WhoCommand());
        commands.put("/msg", new MsgCommand());
        commands.put("/admin", new AdminCommand());
        commands.put("/kick", new KickCommand());
        commands.put("/ban", new BanCommand());
    }

    public static void main(String[] args) throws Exception {
        new Server().start(6001);
    }

    public void start(int port) throws Exception {
        ServerSocket serverSocket = new ServerSocket(port);
        while (true) {
            new ClientHandler(serverSocket.accept(), this).start();   // 1 thread per user
        }
    }

    public Command getCommand(String name) {
        return commands.get(name);
    }

    // synchronized so threads dont mess up the lists at the same time
    public synchronized boolean join(ClientHandler person) {
        User user = person.getUser();
        if (banned.contains(user.getName()) || banned.contains(user.getIp())) return false;
        online.add(person);
        for (Message message : history) person.send(message);
        broadcast(new SystemMessage(user.getName() + " joined"));
        return true;
    }

    public synchronized void leave(ClientHandler person) {
        if (online.remove(person)) broadcast(new SystemMessage(person.getUser().getName() + " left"));
    }

    /** regular chat msg: save to history then send to everyone */
    public synchronized void chat(Message message) {
        history.add(message);
        if (history.size() > 50) history.remove(0);
        broadcast(message);
    }

    /** works for any Message type since each one formats itself */
    public synchronized void broadcast(Message message) {
        for (ClientHandler person : online) person.send(message);
    }

    public synchronized String who() {
        String names = "";
        for (ClientHandler person : online) {
            if (!names.isEmpty()) names += ", ";
            names += person.getUser().getName() + " (" + person.getUser().getCountry() + ")";
        }
        return names;
    }

    public synchronized ClientHandler find(String name) {
        for (ClientHandler person : online) {
            if (person.getUser().getName().equals(name)) return person;
        }
        return null;
    }

    public synchronized void ban(User user) {
        banned.add(user.getName());
        banned.add(user.getIp());
    }
}
