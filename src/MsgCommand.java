/** /msg Name text : slides into someones dms w/ a private msg */
public class MsgCommand implements Command {

    public void execute(ClientHandler sender, String argument, Server server) {
        String[] parts = argument.split(" ", 2);
        ClientHandler target = server.find(parts[0]);
        if (target == null || parts.length < 2) {
            sender.send(new SystemMessage("Use /msg Name text (they must be online)"));
            return;
        }
        Message message = new PrivateMessage(sender.getUser().getName(), parts[1]);
        target.send(message);
        sender.send(message);
    }
}
