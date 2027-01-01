package todo.cli;

import java.awt.*;
import java.io.*;
import java.time.Clock;
import java.util.Arrays;
import java.util.concurrent.*;
import javax.swing.*;
import todo.Bootstrap;

/** Optional desktop terminal for the existing line-oriented Cli. */
public final class RtlConsole {
    private final JFrame window = new JFrame("مدیریت کارهای روزانه");
    private final JTextArea history = new JTextArea(17, 48);
    private final JPasswordField entry = new JPasswordField();
    private final JButton send = new JButton("ثبت");
    private final BlockingQueue<String> answers = new LinkedBlockingQueue<>();
    private final StringWriter pending = new StringWriter();
    private final char mask = entry.getEchoChar();

    private RtlConsole() {
        Font font = new Font(Font.DIALOG, Font.PLAIN, 18);
        history.setEditable(false);
        history.setLineWrap(true);
        history.setWrapStyleWord(true);
        history.setFont(font);
        history.setMargin(new Insets(12,12,12,12));
        entry.setFont(font);
        entry.setHorizontalAlignment(JTextField.RIGHT);
        entry.setEnabled(false);
        send.setEnabled(false);
        entry.addActionListener(e -> submit());
        send.addActionListener(e -> submit());
        JPanel bar = new JPanel(new BorderLayout(8,0));
        bar.add(entry, BorderLayout.CENTER);
        bar.add(send, BorderLayout.LINE_END);
        window.add(new JScrollPane(history));
        window.add(bar, BorderLayout.SOUTH);
        window.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private void submit() {
        if (!entry.isEnabled()) return;
        char[] chars = entry.getPassword();
        entry.setText("");
        entry.setEnabled(false);
        send.setEnabled(false);
        answers.add(new String(chars));
        Arrays.fill(chars, ' ');
    }

    // Only the CLI worker waits. All component changes stay on the event thread.
    private String read(boolean secret) throws IOException {
        String prompt = pending.toString();
        pending.getBuffer().setLength(0);
        SwingUtilities.invokeLater(() -> {
            // Clear previous account output at every prompt.
            history.setText(prompt.endsWith(" > ") ? prompt.substring(0, prompt.length()-3) + " …" : prompt);
            history.setCaretPosition(history.getDocument().getLength());
            entry.setEchoChar(secret ? (mask == 0 ? '•' : mask) : (char)0);
            entry.setEnabled(true);
            send.setEnabled(true);
            entry.requestFocusInWindow();
        });
        try { return answers.take(); }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException();
        }
    }

    private void run() {
        var input = new BufferedReader(Reader.nullReader()) {
            @Override public String readLine() throws IOException { return RtlConsole.this.read(false); }
        };
        try {
            new Cli(Bootstrap.create(Clock.systemDefaultZone()), input,
                    new PrintWriter(pending, true), () -> read(true)).run();
        } catch (IOException e) {
            System.err.println("Input interrupted.");
        } finally {
            SwingUtilities.invokeLater(window::dispose);
        }
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Desktop required. Run the default CLI instead.");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            var terminal = new RtlConsole();
            new Thread(terminal::run, "todo-cli").start();
        });
    }
}
