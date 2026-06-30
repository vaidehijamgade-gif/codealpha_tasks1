package Task1_GradeTracker.src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class GradeTracker extends JFrame {
    private final ArrayList<Student> students = new ArrayList<>();
    private final DefaultTableModel tableModel;
    private final JTextField nameField;
    private final JTextField gradeField;
    private final JLabel averageLabel;
    private final JLabel highestLabel;
    private final JLabel lowestLabel;
    private final ChartPanel chartPanel;

    // Theme colors
    private static final Color BG_COLOR = new Color(18, 18, 18);
    private static final Color CARD_COLOR = new Color(30, 30, 30);
    private static final Color TEXT_COLOR = new Color(240, 240, 240);
    private static final Color ACCENT_COLOR = new Color(98, 0, 238); // Premium Purple
    private static final Color ACCENT_GREEN = new Color(3, 218, 198); // Teal
    private static final Color ACCENT_RED = new Color(207, 102, 121); // Soft Red
    private static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font STAT_FONT = new Font("Segoe UI", Font.BOLD, 22);

    public static class Student {
        private final String name;
        private final double grade;

        public Student(String name, double grade) {
            this.name = name;
            this.grade = grade;
        }

        public String getName() { return name; }
        public double getGrade() { return grade; }
    }

    public GradeTracker() {
        setTitle("Student Grade Tracker");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(15, 15));

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        headerPanel.setBackground(CARD_COLOR);
        JLabel titleLabel = new JLabel("Student Grade Tracker");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_COLOR);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Main Center Panel (Splits Form/Table & Stats/Chart)
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        centerPanel.setBackground(BG_COLOR);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        // Left Panel: Form & Table
        JPanel leftPanel = new JPanel(new BorderLayout(15, 15));
        leftPanel.setBackground(BG_COLOR);

        // Input Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 45, 45), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Student Name:");
        nameLabel.setFont(MAIN_FONT);
        nameLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(nameLabel, gbc);

        nameField = new JTextField();
        nameField.setFont(MAIN_FONT);
        nameField.setBackground(new Color(50, 50, 50));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 1));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        formPanel.add(nameField, gbc);

        JLabel gradeLabel = new JLabel("Grade (0 - 100):");
        gradeLabel.setFont(MAIN_FONT);
        gradeLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formPanel.add(gradeLabel, gbc);

        gradeField = new JTextField();
        gradeField.setFont(MAIN_FONT);
        gradeField.setBackground(new Color(50, 50, 50));
        gradeField.setForeground(Color.WHITE);
        gradeField.setCaretColor(Color.WHITE);
        gradeField.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 1));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        formPanel.add(gradeField, gbc);

        JButton addButton = new JButton("Add Student");
        addButton.setFont(MAIN_FONT);
        addButton.setBackground(ACCENT_COLOR);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        addButton.addActionListener(e -> addStudentData());
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1.0;
        formPanel.add(addButton, gbc);

        leftPanel.add(formPanel, BorderLayout.NORTH);

        // Table panel
        String[] columnNames = {"Student Name", "Grade"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setFont(MAIN_FONT);
        table.setRowHeight(25);
        table.setBackground(CARD_COLOR);
        table.setForeground(TEXT_COLOR);
        table.getTableHeader().setBackground(new Color(40, 40, 40));
        table.getTableHeader().setForeground(TEXT_COLOR);
        table.getTableHeader().setFont(MAIN_FONT);
        table.setGridColor(new Color(45, 45, 45));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 45), 1));
        scrollPane.getViewport().setBackground(BG_COLOR);
        leftPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(leftPanel);

        // Right Panel: Stats & Chart
        JPanel rightPanel = new JPanel(new BorderLayout(15, 15));
        rightPanel.setBackground(BG_COLOR);

        // Stats Display Panel
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        statsPanel.setBackground(BG_COLOR);

        averageLabel = createStatCard("Average Grade", "0.0", ACCENT_GREEN, statsPanel);
        highestLabel = createStatCard("Highest Grade", "N/A", ACCENT_COLOR, statsPanel);
        lowestLabel = createStatCard("Lowest Grade", "N/A", ACCENT_RED, statsPanel);

        rightPanel.add(statsPanel, BorderLayout.NORTH);

        // Custom Chart Panel
        chartPanel = new ChartPanel();
        rightPanel.add(chartPanel, BorderLayout.CENTER);

        centerPanel.add(rightPanel);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JLabel createStatCard(String title, String val, Color accent, JPanel container) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(MAIN_FONT);
        titleLabel.setForeground(new Color(170, 170, 170));
        card.add(titleLabel, BorderLayout.NORTH);

        JLabel valLabel = new JLabel(val);
        valLabel.setFont(STAT_FONT);
        valLabel.setForeground(TEXT_COLOR);
        card.add(valLabel, BorderLayout.CENTER);

        container.add(card);
        return valLabel;
    }

    private void addStudentData() {
        String name = nameField.getText().trim();
        String gradeStr = gradeField.getText().trim();

        if (name.isEmpty() || gradeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both name and grade.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double grade = Double.parseDouble(gradeStr);
            if (grade < 0 || grade > 100) {
                JOptionPane.showMessageDialog(this, "Grade must be between 0 and 100.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            students.add(new Student(name, grade));
            tableModel.addRow(new Object[]{name, String.format("%.2f", grade)});

            nameField.setText("");
            gradeField.setText("");
            updateStats();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Grade must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStats() {
        if (students.isEmpty()) {
            averageLabel.setText("0.0");
            highestLabel.setText("N/A");
            lowestLabel.setText("N/A");
            chartPanel.updateData(new int[4]);
            return;
        }

        double sum = 0;
        double max = -1;
        double min = 101;
        String maxName = "";
        String minName = "";

        int[] distributions = new int[4]; // 0-59 (F), 60-74 (C), 75-89 (B), 90-100 (A)

        for (Student s : students) {
            double g = s.getGrade();
            sum += g;
            if (g > max) {
                max = g;
                maxName = s.getName();
            }
            if (g < min) {
                min = g;
                minName = s.getName();
            }

            if (g < 60) distributions[0]++;
            else if (g < 75) distributions[1]++;
            else if (g < 90) distributions[2]++;
            else distributions[3]++;
        }

        double avg = sum / students.size();
        averageLabel.setText(String.format("%.2f", avg));
        highestLabel.setText(String.format("%.1f (%s)", max, maxName));
        lowestLabel.setText(String.format("%.1f (%s)", min, minName));

        chartPanel.updateData(distributions);
    }

    private class ChartPanel extends JPanel {
        private int[] data = new int[4];

        public ChartPanel() {
            setBackground(CARD_COLOR);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(45, 45, 45), 1),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
        }

        public void updateData(int[] newData) {
            this.data = newData;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            g2d.setColor(TEXT_COLOR);
            g2d.setFont(MAIN_FONT);
            g2d.drawString("Grade Distribution", 15, 25);

            String[] categories = {"F (<60)", "C (60-74)", "B (75-89)", "A (90-100)"};
            Color[] barColors = {ACCENT_RED, new Color(255, 193, 7), ACCENT_COLOR, ACCENT_GREEN};

            int maxCount = 0;
            for (int count : data) {
                if (count > maxCount) maxCount = count;
            }
            if (maxCount == 0) maxCount = 1;

            int padLeft = 50;
            int padBottom = 40;
            int padTop = 50;
            int padRight = 30;

            int chartWidth = width - padLeft - padRight;
            int chartHeight = height - padTop - padBottom;

            // Draw axes
            g2d.setColor(new Color(70, 70, 70));
            g2d.drawLine(padLeft, height - padBottom, width - padRight, height - padBottom); // X-axis

            // Draw bars
            int barCount = categories.length;
            int totalSpacing = 20 * (barCount + 1);
            int barWidth = (chartWidth - totalSpacing) / barCount;

            for (int i = 0; i < barCount; i++) {
                int x = padLeft + 20 + i * (barWidth + 20);
                double ratio = (double) data[i] / maxCount;
                int barHeight = (int) (ratio * (chartHeight - 20));
                int y = height - padBottom - barHeight;

                // Gradient fill for premium look
                g2d.setPaint(new GradientPaint(x, y, barColors[i], x, y + barHeight, barColors[i].darker()));
                g2d.fillRoundRect(x, y, barWidth, barHeight, 6, 6);

                // Label below bar
                g2d.setColor(new Color(170, 170, 170));
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(categories[i]);
                g2d.drawString(categories[i], x + (barWidth - textWidth) / 2, height - padBottom + 20);

                // Count above bar
                if (data[i] > 0) {
                    g2d.setColor(TEXT_COLOR);
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    String valStr = String.valueOf(data[i]);
                    int valWidth = fm.stringWidth(valStr);
                    g2d.drawString(valStr, x + (barWidth - valWidth) / 2, y - 8);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set native look and feel if possible
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new GradeTracker().setVisible(true);
        });
    }
}
