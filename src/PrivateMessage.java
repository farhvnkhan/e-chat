/** dm that only 1 person sees, looks like "(private) Ali: hello" */
public class PrivateMessage extends ChatMessage {

    public PrivateMessage(String sender, String text) {
        super(sender, text);
    }

    public String format() {
        return "(private) " + super.format();
    }
}
