/** /ban Name : same checks as /kick, except they cant come back. cooked by name & ip */
public class BanCommand extends KickCommand {

    protected void punish(ClientHandler target, Server server) {
        server.ban(target.getUser());
        server.broadcast(new SystemMessage(target.getUser().getName() + " was banned"));
        target.disconnect();
    }
}
