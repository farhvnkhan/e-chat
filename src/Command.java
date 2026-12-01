/** any slash cmd a user can type, like /who or /kick Ali */
public interface Command {
    void execute(ClientHandler sender, String argument, Server server) throws Exception;
}
