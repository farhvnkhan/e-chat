/** /kick Name : admins only, boots someone out of the chat */
public class KickCommand implements Command {

    public void execute(ClientHandler sender, String name, Server server) {
        ClientHandler target = server.find(name);
        if (!sender.getUser().isAdmin()) {
            sender.send(new SystemMessage("Only the admin can do that"));
        } else if (target == null) {
            sender.send(new SystemMessage(name + " is not online"));
        } else {
            punish(target, server);
        }
    }

    protected void punish(ClientHandler target, Server server) {
        server.broadcast(new SystemMessage(target.getUser().getName() + " was kicked"));
        target.disconnect();
    }
}
