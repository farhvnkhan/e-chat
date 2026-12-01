/** normal msg someone sent, shows up like "Ali: hello" */
public class ChatMessage extends Message {
    private String sender;

    public ChatMessage(String sender, String text) {
        super(text);
        this.sender = sender;
    }

    public String format() {
        return sender + ": " + getText();
    }
}
