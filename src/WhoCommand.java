/** /who : lists everyone whos online rn */
public class WhoCommand implements Command {

    public void execute(ClientHandler sender, String argument, Server server) {
        sender.send(new SystemMessage("Online: " + server.who()));
    }
}
