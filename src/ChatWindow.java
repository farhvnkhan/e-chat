import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/** dark terminal-vibe ui: chat log ("You:" in blue, everyone else red), btns up top, input box at the bottom */
public class ChatWindow extends JFrame {
    private static final Font FONT = new Font(Font.MONOSPACED, Font.PLAIN, 15);
    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color PANEL = new Color(45, 45, 45);
    private static final Color TEXT = new Color(220, 220, 220);
    private static final Color BLUE = new Color(100, 170, 255);
    private static final Color RED = new Color(255, 110, 110);
    private static final String HELP = "Commands:\n"
            + "  /who             who is online\n"
            + "  /msg Name text   private message\n"
            + "  /admin password  become admin\n"
            + "  /kick Name       (admin) remove someone\n"
            + "  /ban Name        (admin) remove and block someone\n";

    private String myName;
    private Client client;
    private JTextPane log = new JTextPane();
    private JTextField input = new JTextField();

    public ChatWindow(String myName, Client client) {
        super("e-chat");
        this.myName = myName;
        this.client = client;

        log.setEditable(false);
        log.setFont(FONT);
        log.setBackground(BACKGROUND);
        log.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        input.setFont(FONT);
        input.setBackground(PANEL);
        input.setForeground(TEXT);
        input.setCaretColor(TEXT);
        input.addActionListener(e -> sendTyped());   // hit enter to send

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(PANEL);
        top.add(button("Online", () -> client.send("/who")));
        top.add(button("Commands", () -> write(HELP, Color.GRAY, false)));

        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.setBackground(PANEL);
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bottom.add(input);
        bottom.add(button("Send", this::sendTyped), BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(log));
        add(bottom, BorderLayout.SOUTH);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
        show("* You're now chatting with everyone online. Say hi!");
    }

    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(FONT);
        button.setBackground(BACKGROUND);
        button.setForeground(TEXT);
        button.setFocusPainted(false);
        button.addActionListener(e -> action.run());
        return button;
    }

    private void sendTyped() {
        if (input.getText().isEmpty()) return;
        client.send(input.getText());
        input.setText("");
    }

    /** drops a line from the srv into chat: "* ..." is grey, "Name: text" gets colored */
    public void show(String line) {
        SwingUtilities.invokeLater(() -> {
            if (line.startsWith("* ")) {
                write(line.substring(2) + "\n", Color.GRAY, false);
                return;
            }
            int colon = line.indexOf(": ");
            String who = line.substring(0, colon);   // either "Ali" or "(private) Ali"
            boolean mine = who.equals(myName) || who.equals("(private) " + myName);
            write((mine ? who.replace(myName, "You") : who) + ":", mine ? BLUE : RED, true);
            write(line.substring(colon + 1) + "\n", TEXT, false);
        });
    }

    private void write(String text, Color color, boolean bold) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setForeground(style, color);
        StyleConstants.setBold(style, bold);
        StyledDocument doc = log.getStyledDocument();
        try {
            doc.insertString(doc.getLength(), text, style);
        } catch (BadLocationException e) {
            // literally cant happen bc we always append at the end
        }
        log.setCaretPosition(doc.getLength());   // auto scroll to bottom
    }
}
