package Task2_StockTrading.src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class StockTradingPlatform extends JFrame {
    private static final String DATA_FILE = "portfolio_data.txt";
    private final Map<String, Stock> marketStocks = new LinkedHashMap<>();
    private final Portfolio portfolio = new Portfolio(10000.00);
    
    private final DefaultTableModel marketTableModel;
    private final DefaultTableModel portfolioTableModel;
    
    private final JLabel cashLabel;
    private final JLabel assetLabel;
    private final JLabel netWorthLabel;
    private final JComboBox<String> stockSelector;
    private final JTextField quantityField;
    private final JTextArea logArea;
    private final StockChartPanel chartPanel;
    private final javax.swing.Timer marketTimer;

    // Theme Colors
    private static final Color BG_COLOR = new Color(18, 18, 18);
    private static final Color CARD_COLOR = new Color(30, 30, 30);
    private static final Color TEXT_COLOR = new Color(240, 240, 240);
    private static final Color ACCENT_GREEN = new Color(3, 218, 198); // Teal
    private static final Color ACCENT_RED = new Color(207, 102, 121); // Soft Red
    private static final Color ACCENT_BLUE = new Color(33, 150, 243); // Premium Blue
    private static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font STAT_FONT = new Font("Segoe UI", Font.BOLD, 20);

    // Stock Model
    public static class Stock {
        private final String symbol;
        private final String name;
        private double currentPrice;
        private final java.util.List<Double> priceHistory = new ArrayList<>();

        public Stock(String symbol, String name, double initialPrice) {
            this.symbol = symbol;
            this.name = name;
            this.currentPrice = initialPrice;
            for (int i = 0; i < 15; i++) {
                priceHistory.add(initialPrice); // Fill history initially
            }
        }

        public void updatePrice(double pctChange) {
            currentPrice = Math.max(1.0, currentPrice * (1.0 + pctChange));
            priceHistory.add(currentPrice);
            if (priceHistory.size() > 20) {
                priceHistory.remove(0);
            }
        }

        public String getSymbol() { return symbol; }
        public String getName() { return name; }
        public double getCurrentPrice() { return currentPrice; }
        public java.util.List<Double> getPriceHistory() { return priceHistory; }
    }

    // Portfolio Model
    public static class Portfolio {
        private double cash;
        private final Map<String, Integer> holdings = new HashMap<>();

        public Portfolio(double initialCash) {
            this.cash = initialCash;
        }

        public double getCash() { return cash; }
        public void setCash(double cash) { this.cash = cash; }
        public Map<String, Integer> getHoldings() { return holdings; }

        public int getShares(String symbol) {
            return holdings.getOrDefault(symbol, 0);
        }

        public void transact(String symbol, int qty, double price, boolean isBuy) {
            if (isBuy) {
                cash -= qty * price;
                holdings.put(symbol, getShares(symbol) + qty);
            } else {
                cash += qty * price;
                int remaining = getShares(symbol) - qty;
                if (remaining <= 0) {
                    holdings.remove(symbol);
                } else {
                    holdings.put(symbol, remaining);
                }
            }
        }
    }

    public StockTradingPlatform() {
        setTitle("Stock Trading Simulator");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(15, 15));

        // Initialize Market Stocks
        marketStocks.put("AAPL", new Stock("AAPL", "Apple Inc.", 175.50));
        marketStocks.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.", 145.20));
        marketStocks.put("TSLA", new Stock("TSLA", "Tesla Inc.", 210.80));
        marketStocks.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 380.40));
        marketStocks.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 155.10));

        // Load Portfolio Data from File
        loadPortfolio();

        chartPanel = new StockChartPanel();
        chartPanel.setStock(marketStocks.values().iterator().next());
        stockSelector = new JComboBox<>(marketStocks.keySet().toArray(new String[0]));

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        headerPanel.setBackground(CARD_COLOR);
        JLabel titleLabel = new JLabel("Stock Trading Platform");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_COLOR);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Center split pane
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 15, 15));
        mainContent.setBackground(BG_COLOR);
        mainContent.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        // LEFT: Market Data & Trade Operations
        JPanel leftPanel = new JPanel(new BorderLayout(15, 15));
        leftPanel.setBackground(BG_COLOR);

        // Market Data Table
        String[] marketCols = {"Symbol", "Name", "Price", "Change"};
        marketTableModel = new DefaultTableModel(marketCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable marketTable = new JTable(marketTableModel);
        marketTable.setFont(MAIN_FONT);
        marketTable.setRowHeight(30);
        marketTable.setBackground(CARD_COLOR);
        marketTable.setForeground(TEXT_COLOR);
        marketTable.getTableHeader().setBackground(new Color(40, 40, 40));
        marketTable.getTableHeader().setForeground(TEXT_COLOR);
        marketTable.getTableHeader().setFont(MAIN_FONT);
        marketTable.setGridColor(new Color(45, 45, 45));
        marketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        marketTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = marketTable.getSelectedRow();
            if (selectedRow >= 0) {
                String symbol = (String) marketTableModel.getValueAt(selectedRow, 0);
                stockSelector.setSelectedItem(symbol);
                chartPanel.setStock(marketStocks.get(symbol));
            }
        });

        JScrollPane marketScroll = new JScrollPane(marketTable);
        marketScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(45, 45, 45)), "Live Market Data",
                0, 0, MAIN_FONT, TEXT_COLOR
        ));
        marketScroll.getViewport().setBackground(BG_COLOR);
        leftPanel.add(marketScroll, BorderLayout.CENTER);

        // Trade Action Form
        JPanel tradeForm = new JPanel(new GridBagLayout());
        tradeForm.setBackground(CARD_COLOR);
        tradeForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 45, 45)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel stockLbl = new JLabel("Stock Ticker:");
        stockLbl.setFont(MAIN_FONT);
        stockLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        tradeForm.add(stockLbl, gbc);

        stockSelector.setFont(MAIN_FONT);
        stockSelector.setBackground(new Color(50, 50, 50));
        stockSelector.setForeground(Color.WHITE);
        stockSelector.addActionListener(e -> {
            String selected = (String) stockSelector.getSelectedItem();
            if (selected != null) {
                chartPanel.setStock(marketStocks.get(selected));
            }
        });
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        tradeForm.add(stockSelector, gbc);

        JLabel qtyLbl = new JLabel("Shares Volume:");
        qtyLbl.setFont(MAIN_FONT);
        qtyLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        tradeForm.add(qtyLbl, gbc);

        quantityField = new JTextField();
        quantityField.setFont(MAIN_FONT);
        quantityField.setBackground(new Color(50, 50, 50));
        quantityField.setForeground(Color.WHITE);
        quantityField.setCaretColor(Color.WHITE);
        quantityField.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        tradeForm.add(quantityField, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(CARD_COLOR);

        JButton buyBtn = new JButton("Buy Shares");
        buyBtn.setFont(MAIN_FONT);
        buyBtn.setBackground(ACCENT_GREEN);
        buyBtn.setForeground(Color.BLACK);
        buyBtn.setFocusPainted(false);
        buyBtn.addActionListener(e -> handleTransaction(true));
        btnPanel.add(buyBtn);

        JButton sellBtn = new JButton("Sell Shares");
        sellBtn.setFont(MAIN_FONT);
        sellBtn.setBackground(ACCENT_RED);
        sellBtn.setForeground(Color.WHITE);
        sellBtn.setFocusPainted(false);
        sellBtn.addActionListener(e -> handleTransaction(false));
        btnPanel.add(sellBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1.0;
        tradeForm.add(btnPanel, gbc);

        leftPanel.add(tradeForm, BorderLayout.SOUTH);
        mainContent.add(leftPanel);

        // RIGHT: Chart & Portfolio Overview
        JPanel rightPanel = new JPanel(new BorderLayout(15, 15));
        rightPanel.setBackground(BG_COLOR);

        // Custom Live Chart
        rightPanel.add(chartPanel, BorderLayout.CENTER);

        // Portfolio Stats Cards
        JPanel statsContainer = new JPanel(new GridLayout(1, 3, 10, 10));
        statsContainer.setBackground(BG_COLOR);

        cashLabel = createStatCard("Cash Balance", "$10,000.00", ACCENT_BLUE, statsContainer);
        assetLabel = createStatCard("Stock Assets Value", "$0.00", ACCENT_GREEN, statsContainer);
        netWorthLabel = createStatCard("Total Net Worth", "$10,000.00", new Color(224, 64, 251), statsContainer);

        // Holdings Table
        String[] portCols = {"Symbol", "Shares Owned", "Current Price", "Total Valuation"};
        portfolioTableModel = new DefaultTableModel(portCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable portfolioTable = new JTable(portfolioTableModel);
        portfolioTable.setFont(MAIN_FONT);
        portfolioTable.setRowHeight(25);
        portfolioTable.setBackground(CARD_COLOR);
        portfolioTable.setForeground(TEXT_COLOR);
        portfolioTable.getTableHeader().setBackground(new Color(40, 40, 40));
        portfolioTable.getTableHeader().setForeground(TEXT_COLOR);
        portfolioTable.getTableHeader().setFont(MAIN_FONT);
        portfolioTable.setGridColor(new Color(45, 45, 45));

        JScrollPane portfolioScroll = new JScrollPane(portfolioTable);
        portfolioScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(45, 45, 45)), "Your Portfolio Holdings",
                0, 0, MAIN_FONT, TEXT_COLOR
        ));
        portfolioScroll.getViewport().setBackground(BG_COLOR);
        portfolioScroll.setPreferredSize(new Dimension(0, 180));

        JPanel bottomStatsAndPort = new JPanel(new BorderLayout(10, 10));
        bottomStatsAndPort.setBackground(BG_COLOR);
        bottomStatsAndPort.add(statsContainer, BorderLayout.NORTH);
        bottomStatsAndPort.add(portfolioScroll, BorderLayout.CENTER);

        // Activity log at bottom
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(25, 25, 25));
        logArea.setForeground(new Color(150, 200, 150));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(0, 80));
        logScroll.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 45)));
        bottomStatsAndPort.add(logScroll, BorderLayout.SOUTH);

        rightPanel.add(bottomStatsAndPort, BorderLayout.SOUTH);
        mainContent.add(rightPanel);

        add(mainContent, BorderLayout.CENTER);

        // Update initial values
        updateMarketTable();
        updatePortfolioUI();

        // Timer for Market Price fluctuations
        Random rand = new Random();
        marketTimer = new javax.swing.Timer(2500, e -> {
            for (Stock stock : marketStocks.values()) {
                // Random change between -2.5% and +2.6%
                double change = (rand.nextDouble() * 5.1 - 2.5) / 100.0;
                stock.updatePrice(change);
            }
            updateMarketTable();
            updatePortfolioUI();
            chartPanel.repaint();
        });
        marketTimer.start();
    }

    private JLabel createStatCard(String title, String val, Color accent, JPanel container) {
        JPanel card = new JPanel(new BorderLayout(3, 3));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(new Color(170, 170, 170));
        card.add(titleLbl, BorderLayout.NORTH);

        JLabel valLbl = new JLabel(val);
        valLbl.setFont(STAT_FONT);
        valLbl.setForeground(TEXT_COLOR);
        card.add(valLbl, BorderLayout.CENTER);

        container.add(card);
        return valLbl;
    }

    private void updateMarketTable() {
        int selectedRow = -1;
        String selectedSymbol = null;

        // Try to remember selected row
        for (int i = 0; i < marketTableModel.getRowCount(); i++) {
            if (marketTableModel.getValueAt(i, 0).equals(stockSelector.getSelectedItem())) {
                selectedSymbol = (String) marketTableModel.getValueAt(i, 0);
                break;
            }
        }

        marketTableModel.setRowCount(0);
        for (Stock s : marketStocks.values()) {
            java.util.List<Double> hist = s.getPriceHistory();
            double prev = hist.get(hist.size() - 2);
            double diff = s.getCurrentPrice() - prev;
            double pct = (diff / prev) * 100.0;

            String changeStr = String.format("%s%.2f (%.2f%%)", (diff >= 0 ? "+" : ""), diff, pct);
            marketTableModel.addRow(new Object[]{
                    s.getSymbol(),
                    s.getName(),
                    String.format("$%.2f", s.getCurrentPrice()),
                    changeStr
            });
        }
    }

    private void updatePortfolioUI() {
        portfolioTableModel.setRowCount(0);
        double totalAssetVal = 0.0;

        for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
            String sym = entry.getKey();
            int qty = entry.getValue();
            Stock s = marketStocks.get(sym);
            double currentPrice = s != null ? s.getCurrentPrice() : 0.0;
            double totalVal = qty * currentPrice;
            totalAssetVal += totalVal;

            portfolioTableModel.addRow(new Object[]{
                    sym,
                    qty,
                    String.format("$%.2f", currentPrice),
                    String.format("$%.2f", totalVal)
            });
        }

        double netWorth = portfolio.getCash() + totalAssetVal;

        cashLabel.setText(String.format("$%.2f", portfolio.getCash()));
        assetLabel.setText(String.format("$%.2f", totalAssetVal));
        netWorthLabel.setText(String.format("$%.2f", netWorth));
    }

    private void handleTransaction(boolean isBuy) {
        String symbol = (String) stockSelector.getSelectedItem();
        String qtyStr = quantityField.getText().trim();

        if (symbol == null || qtyStr.isEmpty()) {
            logMessage("Error: Missing stock selection or volume.");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                logMessage("Error: Transaction volume must be positive.");
                return;
            }

            Stock s = marketStocks.get(symbol);
            double price = s.getCurrentPrice();
            double totalCost = qty * price;

            if (isBuy) {
                if (portfolio.getCash() < totalCost) {
                    logMessage("Insufficient funds to buy " + qty + " shares of " + symbol + " (Requires: " + String.format("$%.2f", totalCost) + ")");
                    return;
                }
                portfolio.transact(symbol, qty, price, true);
                logMessage("BOUGHT " + qty + " shares of " + symbol + " @ " + String.format("$%.2f", price) + " (Spent " + String.format("$%.2f", totalCost) + ")");
            } else {
                int owned = portfolio.getShares(symbol);
                if (owned < qty) {
                    logMessage("Cannot sell " + qty + " shares of " + symbol + " (You only own " + owned + ")");
                    return;
                }
                portfolio.transact(symbol, qty, price, false);
                logMessage("SOLD " + qty + " shares of " + symbol + " @ " + String.format("$%.2f", price) + " (Earned " + String.format("$%.2f", totalCost) + ")");
            }

            quantityField.setText("");
            updatePortfolioUI();
            savePortfolio();

        } catch (NumberFormatException e) {
            logMessage("Error: Volume must be a whole number.");
        }
    }

    private void logMessage(String msg) {
        logArea.append("[" + new java.text.SimpleDateFormat("HH:mm:ss").format(new Date()) + "] " + msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // Save portfolio state to file
    private void savePortfolio() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            pw.println("CASH:" + portfolio.getCash());
            for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
                pw.println(entry.getKey() + ":" + entry.getValue());
            }
        } catch (IOException e) {
            logMessage("Failed to save portfolio state locally.");
        }
    }

    // Load portfolio state from file
    private void loadPortfolio() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    if (parts[0].equals("CASH")) {
                        portfolio.setCash(Double.parseDouble(parts[1]));
                    } else {
                        portfolio.getHoldings().put(parts[0], Integer.parseInt(parts[1]));
                    }
                }
            }
        } catch (Exception e) {
            // Revert to defaults if file corrupt
            portfolio.setCash(10000.00);
            portfolio.getHoldings().clear();
        }
    }

    // Custom 2D Line Chart Panel for Stock Price History
    private class StockChartPanel extends JPanel {
        private Stock currentStock;

        public StockChartPanel() {
            setBackground(CARD_COLOR);
            setBorder(BorderFactory.createLineBorder(new Color(45, 45, 45)));
            setPreferredSize(new Dimension(0, 220));
        }

        public void setStock(Stock stock) {
            this.currentStock = stock;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (currentStock == null) return;

            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padLeft = 60;
            int padBottom = 40;
            int padTop = 45;
            int padRight = 30;

            // Draw Stock Ticker Details Header
            g2d.setColor(TEXT_COLOR);
            g2d.setFont(TITLE_FONT);
            g2d.drawString(currentStock.getSymbol() + " - " + currentStock.getName(), 15, 25);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2d.drawString("Live Price Trend (Last 20 updates)", 15, 40);

            java.util.List<Double> hist = currentStock.getPriceHistory();
            if (hist.size() < 2) return;

            // Calculate min/max price for chart bounds
            double maxVal = Double.MIN_VALUE;
            double minVal = Double.MAX_VALUE;
            for (double price : hist) {
                if (price > maxVal) maxVal = price;
                if (price < minVal) minVal = price;
            }

            // Pad min/max slightly
            double padding = (maxVal - minVal) * 0.15;
            if (padding == 0) padding = 1.0;
            maxVal += padding;
            minVal = Math.max(0, minVal - padding);

            int chartWidth = width - padLeft - padRight;
            int chartHeight = height - padTop - padBottom;

            // Draw Y-axis grid lines
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2d.setColor(new Color(55, 55, 55));
            int gridRows = 4;
            for (int i = 0; i <= gridRows; i++) {
                int y = padTop + (chartHeight * i / gridRows);
                double priceVal = maxVal - ((maxVal - minVal) * i / gridRows);
                g2d.drawLine(padLeft, y, width - padRight, y);
                g2d.setColor(new Color(150, 150, 150));
                g2d.drawString(String.format("$%.2f", priceVal), 10, y + 4);
                g2d.setColor(new Color(55, 55, 55));
            }

            // Draw Price Trend Line
            int size = hist.size();
            int[] xPoints = new int[size];
            int[] yPoints = new int[size];

            for (int i = 0; i < size; i++) {
                xPoints[i] = padLeft + (chartWidth * i / (size - 1));
                double price = hist.get(i);
                double ratio = (price - minVal) / (maxVal - minVal);
                yPoints[i] = height - padBottom - (int) (ratio * chartHeight);
            }

            // Choose color based on trend
            double trendDiff = hist.get(size - 1) - hist.get(0);
            Color lineColor = (trendDiff >= 0) ? ACCENT_GREEN : ACCENT_RED;

            g2d.setColor(lineColor);
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.drawPolyline(xPoints, yPoints, size);

            // Fill under the line with subtle transparency gradient
            g2d.setStroke(new BasicStroke(1.0f));
            int[] xPoly = new int[size + 2];
            int[] yPoly = new int[size + 2];
            System.arraycopy(xPoints, 0, xPoly, 0, size);
            System.arraycopy(yPoints, 0, yPoly, 0, size);
            xPoly[size] = xPoints[size - 1];
            yPoly[size] = height - padBottom;
            xPoly[size + 1] = xPoints[0];
            yPoly[size + 1] = height - padBottom;

            g2d.setPaint(new GradientPaint(0, padTop, new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 40),
                                           0, height - padBottom, new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 0)));
            g2d.fillPolygon(xPoly, yPoly, size + 2);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new StockTradingPlatform().setVisible(true);
        });
    }
}
