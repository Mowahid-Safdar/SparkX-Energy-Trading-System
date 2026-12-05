
package sparkX.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

import sparkX.ai.PlatformSupportService;

public class PlatformSupportPanel extends JPanel {

    private final PlatformSupportService supportService;

    private JTextArea conversationArea;
    private JTextField questionField;
    private JButton sendButton;
    private JButton clearButton;

    private final Color background = new Color(16, 20, 24);
    private final Color panel = new Color(27, 35, 43);
    private final Color green = new Color(0, 199, 129);
    private final Color blue = new Color(45, 140, 230);
    private final Color text = new Color(241, 245, 249);
    private final Color muted = new Color(154, 168, 181);

    public PlatformSupportPanel(String participantRole) {

        supportService = new PlatformSupportService(participantRole);

        setLayout(new BorderLayout(12, 12));
        setBackground(background);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        createHeader(participantRole);
        createConversationArea();
        createInputArea();

        addWelcomeMessage(participantRole);
    }

    private void createHeader(String participantRole) {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(background);
        header.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(background);

        JLabel title = new JLabel("Platform Support");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(text);

        JLabel subtitle = new JLabel(
            "Ask questions about using SparkX and its features."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(muted);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        clearButton = new JButton("Clear Chat");
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        clearButton.setForeground(text);
        clearButton.setBackground(panel);
        clearButton.setFocusPainted(false);
        clearButton.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(muted),
                new EmptyBorder(8, 14, 8, 14)
            )
        );
        clearButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        clearButton.addActionListener(e -> clearConversation());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(clearButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void createConversationArea() {

        conversationArea = new JTextArea();

        conversationArea.setEditable(false);
        conversationArea.setLineWrap(true);
        conversationArea.setWrapStyleWord(true);
        conversationArea.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );
        conversationArea.setForeground(text);
        conversationArea.setBackground(panel);
        conversationArea.setCaretColor(text);
        conversationArea.setBorder(
            new EmptyBorder(18, 18, 18, 18)
        );

        JScrollPane scrollPane = new JScrollPane(conversationArea);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(55, 68, 80)
            )
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createInputArea() {

        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(background);
        inputPanel.setBorder(new EmptyBorder(8, 0, 0, 0));

        questionField = new JTextField();

        questionField.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );
        questionField.setForeground(text);
        questionField.setBackground(panel);
        questionField.setCaretColor(text);
        questionField.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(55, 68, 80)
                ),
                new EmptyBorder(12, 12, 12, 12)
            )
        );

        questionField.setToolTipText(
            "Type your question about SparkX..."
        );

        sendButton = new JButton("Send");

        sendButton.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );
        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(blue);
        sendButton.setFocusPainted(false);
        sendButton.setBorder(
            new EmptyBorder(12, 24, 12, 24)
        );
        sendButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        sendButton.addActionListener(this::sendQuestion);

        questionField.addActionListener(this::sendQuestion);

        inputPanel.add(questionField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        add(inputPanel, BorderLayout.SOUTH);
    }

    private void addWelcomeMessage(String participantRole) {

        conversationArea.append(
            "SPARKX PLATFORM SUPPORT\n"
            + "----------------------------------------\n\n"
            + "Hello! Welcome to SparkX Platform Support.\n\n"
            + "You are currently using the "
            + participantRole
            + " support interface.\n\n"
            + "You can ask questions about:\n"
            + "- Your participant profile\n"
            + "- Marketplace functionality\n"
            + "- Publishing or purchasing energy offers\n"
            + "- Transaction history\n"
            + "- General SparkX platform functionality\n\n"
            + "How can I help you today?\n\n"
            + "----------------------------------------\n\n"
        );
    }

    private void sendQuestion(ActionEvent event) {

        String question = questionField.getText().trim();

        if (question.isEmpty()) {
            return;
        }

        questionField.setText("");

        appendMessage("YOU", question);

        sendButton.setEnabled(false);
        questionField.setEnabled(false);

        appendMessage(
            "SPARKX SUPPORT",
            "Thinking... Please wait."
        );

        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

                @Override
                protected String doInBackground() throws Exception {

                    return supportService.askQuestion(question);
                }

                @Override
                protected void done() {

                    try {

                        String response = get();

                        removeThinkingMessage();

                        appendMessage("SPARKX SUPPORT", response);

                    } catch (Exception ex) {

                        removeThinkingMessage();

                        appendMessage(
                            "SPARKX SUPPORT",
                            "Sorry, I couldn't process your question.\n\n"
                            + "Error: "
                            + getErrorMessage(ex)
                        );
                    }

                    sendButton.setEnabled(true);
                    questionField.setEnabled(true);
                    questionField.requestFocusInWindow();
                }
            };

        worker.execute();
    }

    private void appendMessage(String sender, String message) {

        conversationArea.append(
            sender + "\n"
            + message + "\n\n"
            + "----------------------------------------\n\n"
        );

        conversationArea.setCaretPosition(
            conversationArea.getDocument().getLength()
        );
    }

    private void removeThinkingMessage() {

        String marker =
            "SPARKX SUPPORT\nThinking... Please wait.\n\n";

        String currentText = conversationArea.getText();

        int index = currentText.lastIndexOf(marker);

        if (index != -1) {

            conversationArea.replaceRange(
                "",
                index,
                index + marker.length()
            );
        }
    }

    private void clearConversation() {

        supportService.clearConversation();

        conversationArea.setText("");

        addWelcomeMessage("Participant");

        questionField.setText("");
        questionField.requestFocusInWindow();
    }

    private String getErrorMessage(Exception ex) {

        Throwable cause = ex.getCause();

        if (cause != null && cause.getMessage() != null) {
            return cause.getMessage();
        }

        if (ex.getMessage() != null) {
            return ex.getMessage();
        }

        return "An unexpected error occurred.";
    }
}
