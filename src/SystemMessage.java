/** msg straight from the srv, shows up like "* Ali joined" */
public class SystemMessage extends Message {

    public SystemMessage(String text) {
        super(text);
    }

    public String format() {
        return "* " + getText();
    }
}
