package Task3_AIChatbot.src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.*;

public class AIChatbot extends JFrame {
    private final JPanel chatArea;
    private final JTextField inputField;
    private final JScrollPane scrollPane;
    private final JLabel statusLabel;
    
    // Knowledge Base mapping: keyword lists -> responses
    private final Map<String, String> faqDatabase = new LinkedHashMap<>();
    
    // Theme Colors
    private static final Color BG_COLOR = new Color(18, 18, 18);
    private static final Color CARD_COLOR = new Color(30, 30, 30);
    private static final Color TEXT_COLOR = new Color(240, 240, 240);
    private static final Color USER_BUBBLE_COLOR = new Color(98, 0, 238); // Royal Purple
    private static final Color BOT_BUBBLE_COLOR = new Color(45, 45, 45); // Dark Charcoal
    private static final Color ACCENT_GREEN = new Color(3, 218, 198); // Teal
    
    private static final Font CHAT_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);

    public AIChatbot() {
        setTitle("AI Desktop Chatbot");
        setSize(550, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(0, 0));

        // Initialize Knowledge Base
        faqDatabase.put("hello hi hey greetings", "Hello there! How can I help you today?");
        faqDatabase.put("how are you doing", "I'm doing great, thank you! I'm ready to answer your questions.");
        faqDatabase.put("name who are you", "I am AlphaBot, your intelligent Java-based virtual assistant.");
        faqDatabase.put("what is ai artificial intelligence", "Artificial Intelligence (AI) simulates human intelligence processes through computer systems, especially learning, reasoning, and self-correction.");
        faqDatabase.put("codealpha program java tasks", "CodeAlpha is an excellent training platform. You are currently running the Task 3 chatbot program!");
        faqDatabase.put("java version", "Java is a class-based, object-oriented programming language designed to have as few implementation dependencies as possible.");
        faqDatabase.put("bye goodbye exit quit", "Goodbye! Have an amazing day ahead.");
        faqDatabase.put("help commands what can you do", "I can answer questions about AI, Java, CodeAlpha, or custom queries. Click 'Train Bot' to teach me new answers!");

        // Top Header
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBackground(CARD_COLOR);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));
        
        JLabel title = new JLabel("AlphaBot Chat assistant");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT_COLOR);
        header.add(title, BorderLayout.WEST);

        statusLabel = new JLabel("Online");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(ACCENT_GREEN);
        header.add(statusLabel, BorderLayout.SOUTH);

        JButton trainButton = new JButton("Train Bot");
        trainButton.setFont(CHAT_FONT);
        trainButton.setBackground(ACCENT_GREEN);
        trainButton.setForeground(Color.BLACK);
        trainButton.setFocusPainted(false);
        trainButton.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        trainButton.addActionListener(e -> showTrainingDialog());
        header.add(trainButton, BorderLayout.EAST);
        
        add(header, BorderLayout.NORTH);

        // Chat Conversation Panel
        chatArea = new JPanel();
        chatArea.setBackground(BG_COLOR);
        chatArea.setLayout(new BoxLayout(chatArea, BoxLayout.Y_AXIS));
        chatArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(BG_COLOR);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Input Control Panel
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBackground(CARD_COLOR);
        inputPanel.setBorder(new EmptyBorder(12, 15, 12, 15));

        inputField = new JTextField();
        inputField.setFont(CHAT_FONT);
        inputField.setBackground(new Color(50, 50, 50));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(75, 75, 75), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    processUserMessage();
                }
            }
        });
        inputPanel.add(inputField, BorderLayout.CENTER);

        JButton sendButton = new JButton("Send");
        sendButton.setFont(BOLD_FONT);
        sendButton.setBackground(USER_BUBBLE_COLOR);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        sendButton.addActionListener(e -> processUserMessage());
        inputPanel.add(sendButton, BorderLayout.EAST);

        add(inputPanel, BorderLayout.SOUTH);

        // Welcome Message
        appendMessage("Hello! I am AlphaBot. Ask me anything, or click 'Train Bot' to add new capabilities.", false);
    }

    private void processUserMessage() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty()) return;

        inputField.setText("");
        appendMessage(msg, true);

        // Set state to typing
        statusLabel.setText("typing...");
        statusLabel.setForeground(Color.LIGHT_GRAY);

        // Simulate thinking latency
        javax.swing.Timer botDelayTimer = new javax.swing.Timer(1000, e -> {
            String reply = generateBotResponse(msg);
            appendMessage(reply, false);
            statusLabel.setText("Online");
            statusLabel.setForeground(ACCENT_GREEN);
        });
        botDelayTimer.setRepeats(false);
        botDelayTimer.start();
    }

    private void appendMessage(String text, boolean isUser) {
        JPanel bubbleContainer = new JPanel(new BorderLayout());
        bubbleContainer.setBackground(BG_COLOR);
        bubbleContainer.setBorder(new EmptyBorder(5, 0, 5, 0));

        // Create Chat Bubble Panel
        JPanel bubble = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(isUser ? USER_BUBBLE_COLOR : BOT_BUBBLE_COLOR);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2d.dispose();
            }
        };
        bubble.setOpaque(false);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel label = new JLabel("<html><p style=\"width: 250px;\">" + text.replaceAll("\n", "<br>") + "</p></html>");
        label.setFont(CHAT_FONT);
        label.setForeground(TEXT_COLOR);
        bubble.add(label, BorderLayout.CENTER);

        if (isUser) {
            bubbleContainer.add(bubble, BorderLayout.EAST);
        } else {
            bubbleContainer.add(bubble, BorderLayout.WEST);
        }

        chatArea.add(bubbleContainer);
        chatArea.revalidate();
        chatArea.repaint();

        // Autoscroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    // NLP Matching logic: Keyword Similarity Scoring
    private String generateBotResponse(String input) {
        String cleanInput = input.toLowerCase().replaceAll("[^a-zA-Z0-9\\s]", "");
        String[] inputTokens = cleanInput.split("\\s+");

        String bestMatchResponse = "I am not quite sure how to respond to that. Can you teach me? Click the 'Train Bot' button at the top!";
        double highestScore = 0.0;

        for (Map.Entry<String, String> entry : faqDatabase.entrySet()) {
            String keywords = entry.getKey();
            String response = entry.getValue();
            
            String[] keyTokens = keywords.split("\\s+");
            
            // Calculate similarity score (intersection ratio)
            int matches = 0;
            for (String token : inputTokens) {
                for (String key : keyTokens) {
                    if (token.equals(key) || token.contains(key) || key.contains(token)) {
                        matches++;
                        break;
                    }
                }
            }

            double score = (double) matches / Math.max(keyTokens.length, inputTokens.length);
            // Boost exact matches or high overlap
            if (score > highestScore && matches > 0) {
                highestScore = score;
                bestMatchResponse = response;
            }
        }

        // Catch basic greetings fallback if score is low but input is greeting
        if (highestScore < 0.2) {
            if (cleanInput.contains("hello") || cleanInput.contains("hi") || cleanInput.contains("hey")) {
                return faqDatabase.get("hello hi hey greetings");
            }
        }

        return bestMatchResponse;
    }

    private void showTrainingDialog() {
        JDialog dialog = new JDialog(this, "Train AlphaBot", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(CARD_COLOR);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel qLbl = new JLabel("Trigger Keywords (space-separated):");
        qLbl.setFont(CHAT_FONT);
        qLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        dialog.add(qLbl, gbc);

        JTextField qField = new JTextField();
        qField.setFont(CHAT_FONT);
        qField.setBackground(new Color(50, 50, 50));
        qField.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(qField, gbc);

        JLabel rLbl = new JLabel("Bot Response Message:");
        rLbl.setFont(CHAT_FONT);
        rLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(rLbl, gbc);

        JTextArea rArea = new JTextArea(3, 20);
        rArea.setFont(CHAT_FONT);
        rArea.setBackground(new Color(50, 50, 50));
        rArea.setForeground(Color.WHITE);
        rArea.setLineWrap(true);
        rArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(rArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(75, 75, 75)));
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(scroll, gbc);

        JButton saveBtn = new JButton("Save training");
        saveBtn.setFont(BOLD_FONT);
        saveBtn.setBackground(ACCENT_GREEN);
        saveBtn.setForeground(Color.BLACK);
        saveBtn.addActionListener(e -> {
            String keywords = qField.getText().trim().toLowerCase();
            String response = rArea.getText().trim();

            if (keywords.isEmpty() || response.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Fields cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            faqDatabase.put(keywords, response);
            JOptionPane.showMessageDialog(dialog, "Training success! AlphaBot learned a new answer.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(saveBtn, gbc);

        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new AIChatbot().setVisible(true);
        });
    }
}
