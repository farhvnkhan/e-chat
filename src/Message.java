/** base class for any msg shown in chat. each type handles its own formatting */
public abstract class Message {
    private String text;

    public Message(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public abstract String format();
}
