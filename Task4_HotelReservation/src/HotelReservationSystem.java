package Task4_HotelReservation.src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class HotelReservationSystem extends JFrame {
    private static final String DATA_FILE = "hotel_data.txt";
    private final Map<Integer, Room> rooms = new LinkedHashMap<>();
    private final ArrayList<Reservation> bookings = new ArrayList<>();
    
    private final JPanel gridPanel;
    private final JComboBox<String> filterCategory;
    private final JComboBox<String> filterStatus;
    private final DefaultTableModel bookingsTableModel;

    // Theme Colors
    private static final Color BG_COLOR = new Color(18, 18, 18);
    private static final Color CARD_COLOR = new Color(30, 30, 30);
    private static final Color TEXT_COLOR = new Color(240, 240, 240);
    private static final Color ACCENT_GREEN = new Color(3, 218, 198); // Available Teal
    private static final Color ACCENT_RED = new Color(207, 102, 121); // Occupied Red
    private static final Color ACCENT_BLUE = new Color(98, 0, 238); // Brand Purple
    
    private static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);

    public static class Room {
        private final int roomNumber;
        private final String category; // Standard, Deluxe, Suite
        private final double pricePerNight;
        private boolean isBooked;

        public Room(int roomNumber, String category, double pricePerNight, boolean isBooked) {
            this.roomNumber = roomNumber;
            this.category = category;
            this.pricePerNight = pricePerNight;
            this.isBooked = isBooked;
        }

        public int getRoomNumber() { return roomNumber; }
        public String getCategory() { return category; }
        public double getPricePerNight() { return pricePerNight; }
        public boolean isBooked() { return isBooked; }
        public void setBooked(boolean booked) { isBooked = booked; }
    }

    public static class Reservation {
        private final String id;
        private final String guestName;
        private final int roomNumber;
        private final int nights;
        private final double totalPaid;

        public Reservation(String id, String guestName, int roomNumber, int nights, double totalPaid) {
            this.id = id;
            this.guestName = guestName;
            this.roomNumber = roomNumber;
            this.nights = nights;
            this.totalPaid = totalPaid;
        }

        public String getId() { return id; }
        public String getGuestName() { return guestName; }
        public int getRoomNumber() { return roomNumber; }
        public int getNights() { return nights; }
        public double getTotalPaid() { return totalPaid; }
    }

    public HotelReservationSystem() {
        setTitle("Grand Horizon Hotel Booking Panel");
        setSize(1050, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(15, 15));

        // Initialize Rooms Database
        initializeRooms();

        // Load Bookings Data from File
        loadDatabase();

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        headerPanel.setBackground(CARD_COLOR);
        JLabel titleLabel = new JLabel("Grand Horizon Hotel Reservation System");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_COLOR);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Sidebar Navigation
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(MAIN_FONT);
        tabbedPane.setBackground(BG_COLOR);
        tabbedPane.setForeground(TEXT_COLOR);

        // TAB 1: Rooms Grid Dashboard
        JPanel roomsTab = new JPanel(new BorderLayout(15, 15));
        roomsTab.setBackground(BG_COLOR);
        roomsTab.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(CARD_COLOR);
        filterPanel.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 45)));

        JLabel catLbl = new JLabel("Room Category:");
        catLbl.setFont(MAIN_FONT);
        catLbl.setForeground(TEXT_COLOR);
        filterPanel.add(catLbl);

        filterCategory = new JComboBox<>(new String[]{"All Categories", "Standard", "Deluxe", "Suite"});
        filterCategory.setFont(MAIN_FONT);
        filterCategory.setBackground(new Color(50, 50, 50));
        filterCategory.setForeground(Color.WHITE);
        filterCategory.addActionListener(e -> updateRoomsGrid());
        filterPanel.add(filterCategory);

        JLabel statLbl = new JLabel("Availability:");
        statLbl.setFont(MAIN_FONT);
        statLbl.setForeground(TEXT_COLOR);
        filterPanel.add(statLbl);

        filterStatus = new JComboBox<>(new String[]{"All Rooms", "Available Only", "Booked Only"});
        filterStatus.setFont(MAIN_FONT);
        filterStatus.setBackground(new Color(50, 50, 50));
        filterStatus.setForeground(Color.WHITE);
        filterStatus.addActionListener(e -> updateRoomsGrid());
        filterPanel.add(filterStatus);

        roomsTab.add(filterPanel, BorderLayout.NORTH);

        // Grid Display
        gridPanel = new JPanel(new GridLayout(0, 4, 15, 15));
        gridPanel.setBackground(BG_COLOR);

        JScrollPane gridScroll = new JScrollPane(gridPanel);
        gridScroll.setBorder(null);
        gridScroll.getViewport().setBackground(BG_COLOR);
        roomsTab.add(gridScroll, BorderLayout.CENTER);

        // Legend Panel
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 5));
        legendPanel.setBackground(BG_COLOR);
        createLegendItem(ACCENT_GREEN, "Available Rooms", legendPanel);
        createLegendItem(ACCENT_RED, "Booked / Occupied Rooms", legendPanel);
        roomsTab.add(legendPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Search & Book Rooms", roomsTab);

        // TAB 2: Bookings Listing
        JPanel bookingsTab = new JPanel(new BorderLayout(15, 15));
        bookingsTab.setBackground(BG_COLOR);
        bookingsTab.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] bookCols = {"Booking ID", "Guest Name", "Room Number", "Nights Stayed", "Payment Settled"};
        bookingsTableModel = new DefaultTableModel(bookCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable bookingsTable = new JTable(bookingsTableModel);
        bookingsTable.setFont(MAIN_FONT);
        bookingsTable.setRowHeight(28);
        bookingsTable.setBackground(CARD_COLOR);
        bookingsTable.setForeground(TEXT_COLOR);
        bookingsTable.getTableHeader().setBackground(new Color(40, 40, 40));
        bookingsTable.getTableHeader().setForeground(TEXT_COLOR);
        bookingsTable.getTableHeader().setFont(MAIN_FONT);
        bookingsTable.setGridColor(new Color(45, 45, 45));

        JScrollPane bookScroll = new JScrollPane(bookingsTable);
        bookScroll.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 45)));
        bookScroll.getViewport().setBackground(BG_COLOR);
        bookingsTab.add(bookScroll, BorderLayout.CENTER);

        // Cancel Reservation Panel
        JPanel cancelPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        cancelPanel.setBackground(CARD_COLOR);
        cancelPanel.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 45)));

        JButton cancelBtn = new JButton("Cancel Selected Booking");
        cancelBtn.setFont(BOLD_FONT);
        cancelBtn.setBackground(ACCENT_RED);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> {
            int selectedRow = bookingsTable.getSelectedRow();
            if (selectedRow >= 0) {
                String bookingId = (String) bookingsTableModel.getValueAt(selectedRow, 0);
                cancelReservation(bookingId);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a booking from the table first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        cancelPanel.add(cancelBtn);
        bookingsTab.add(cancelPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Manage Reservations", bookingsTab);

        add(tabbedPane, BorderLayout.CENTER);

        // Render Rooms Grid and Load Bookings Table
        updateRoomsGrid();
        updateBookingsTable();
    }

    private void createLegendItem(Color color, String text, JPanel panel) {
        JPanel indicator = new JPanel();
        indicator.setBackground(color);
        indicator.setPreferredSize(new Dimension(16, 16));
        panel.add(indicator);
        JLabel lbl = new JLabel(text);
        lbl.setFont(MAIN_FONT);
        lbl.setForeground(TEXT_COLOR);
        panel.add(lbl);
    }

    private void initializeRooms() {
        // Standard rooms (100)
        for (int i = 101; i <= 106; i++) {
            rooms.put(i, new Room(i, "Standard", 99.00, false));
        }
        // Deluxe rooms (180)
        for (int i = 201; i <= 204; i++) {
            rooms.put(i, new Room(i, "Deluxe", 179.00, false));
        }
        // Suite rooms (350)
        for (int i = 301; i <= 302; i++) {
            rooms.put(i, new Room(i, "Suite", 349.00, false));
        }
    }

    private void updateRoomsGrid() {
        gridPanel.removeAll();

        String selCategory = (String) filterCategory.getSelectedItem();
        String selStatus = (String) filterStatus.getSelectedItem();

        for (Room r : rooms.values()) {
            // Apply category filter
            if (!selCategory.equals("All Categories") && !r.getCategory().equalsIgnoreCase(selCategory)) {
                continue;
            }
            // Apply availability filter
            if (selStatus.equals("Available Only") && r.isBooked()) continue;
            if (selStatus.equals("Booked Only") && !r.isBooked()) continue;

            JPanel roomCard = new JPanel(new BorderLayout(5, 5));
            roomCard.setBackground(CARD_COLOR);
            roomCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(r.isBooked() ? ACCENT_RED : ACCENT_GREEN, 2),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));

            JLabel numLabel = new JLabel("Room " + r.getRoomNumber());
            numLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            numLabel.setForeground(TEXT_COLOR);
            roomCard.add(numLabel, BorderLayout.NORTH);

            JPanel centerInfo = new JPanel(new GridLayout(2, 1));
            centerInfo.setBackground(CARD_COLOR);
            JLabel catLabel = new JLabel("Category: " + r.getCategory());
            catLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            catLabel.setForeground(Color.LIGHT_GRAY);
            centerInfo.add(catLabel);

            JLabel priceLabel = new JLabel(String.format("$%.2f / night", r.getPricePerNight()));
            priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            priceLabel.setForeground(ACCENT_GREEN);
            centerInfo.add(priceLabel);
            roomCard.add(centerInfo, BorderLayout.CENTER);

            JButton actionBtn = new JButton(r.isBooked() ? "View Details" : "Book Room");
            actionBtn.setFont(BOLD_FONT);
            actionBtn.setBackground(r.isBooked() ? new Color(60, 60, 60) : ACCENT_BLUE);
            actionBtn.setForeground(Color.WHITE);
            actionBtn.setFocusPainted(false);
            actionBtn.addActionListener(e -> {
                if (r.isBooked()) {
                    showBookingDetails(r.getRoomNumber());
                } else {
                    showBookingWizard(r);
                }
            });
            roomCard.add(actionBtn, BorderLayout.SOUTH);

            gridPanel.add(roomCard);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void updateBookingsTable() {
        bookingsTableModel.setRowCount(0);
        for (Reservation r : bookings) {
            bookingsTableModel.addRow(new Object[]{
                    r.getId(),
                    r.getGuestName(),
                    r.getRoomNumber(),
                    r.getNights(),
                    String.format("$%.2f", r.getTotalPaid())
            });
        }
    }

    private void showBookingWizard(Room room) {
        JDialog dialog = new JDialog(this, "Book Room " + room.getRoomNumber(), true);
        dialog.setSize(450, 420);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(CARD_COLOR);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Room " + room.getRoomNumber() + " Booking Wizard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        dialog.add(title, gbc);

        gbc.gridwidth = 1;
        JLabel nameLbl = new JLabel("Guest Full Name:");
        nameLbl.setFont(MAIN_FONT);
        nameLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(nameLbl, gbc);

        JTextField nameField = new JTextField();
        nameField.setFont(MAIN_FONT);
        nameField.setBackground(new Color(50, 50, 50));
        nameField.setForeground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 1;
        dialog.add(nameField, gbc);

        JLabel nightsLbl = new JLabel("Nights of Stay:");
        nightsLbl.setFont(MAIN_FONT);
        nightsLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(nightsLbl, gbc);

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, 30, 1);
        JSpinner nightsSpinner = new JSpinner(spinnerModel);
        nightsSpinner.setFont(MAIN_FONT);
        gbc.gridx = 1; gbc.gridy = 2;
        dialog.add(nightsSpinner, gbc);

        JLabel costLbl = new JLabel("Total Bill Estimate:");
        costLbl.setFont(MAIN_FONT);
        costLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(costLbl, gbc);

        JLabel estimateVal = new JLabel(String.format("$%.2f", room.getPricePerNight()));
        estimateVal.setFont(new Font("Segoe UI", Font.BOLD, 15));
        estimateVal.setForeground(ACCENT_GREEN);
        gbc.gridx = 1; gbc.gridy = 3;
        dialog.add(estimateVal, gbc);

        nightsSpinner.addChangeListener(e -> {
            int n = (int) nightsSpinner.getValue();
            estimateVal.setText(String.format("$%.2f", room.getPricePerNight() * n));
        });

        // Payment Info Section
        JLabel separator = new JLabel("___________________ Payment Info ___________________");
        separator.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        dialog.add(separator, gbc);

        gbc.gridwidth = 1;
        JLabel cardLbl = new JLabel("Credit Card Number:");
        cardLbl.setFont(MAIN_FONT);
        cardLbl.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 5;
        dialog.add(cardLbl, gbc);

        JTextField cardField = new JTextField("4111 2222 3333 4444");
        cardField.setFont(MAIN_FONT);
        cardField.setBackground(new Color(50, 50, 50));
        cardField.setForeground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 5;
        dialog.add(cardField, gbc);

        JButton confirmBtn = new JButton("Process Payment & Book");
        confirmBtn.setFont(BOLD_FONT);
        confirmBtn.setBackground(ACCENT_GREEN);
        confirmBtn.setForeground(Color.BLACK);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        dialog.add(confirmBtn, gbc);

        confirmBtn.addActionListener(e -> {
            String guest = nameField.getText().trim();
            String card = cardField.getText().trim();
            int nights = (int) nightsSpinner.getValue();

            if (guest.isEmpty() || card.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please complete all inputs.", "Form Verification", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Simulate Credit Card transaction loading spinner
            confirmBtn.setText("Validating details...");
            confirmBtn.setEnabled(false);

            javax.swing.Timer timer = new javax.swing.Timer(1200, evt -> {
                String bookingId = "BK-" + (1000 + bookings.size() + new Random().nextInt(9000));
                double payment = room.getPricePerNight() * nights;

                room.setBooked(true);
                Reservation res = new Reservation(bookingId, guest, room.getRoomNumber(), nights, payment);
                bookings.add(res);

                saveDatabase();
                updateRoomsGrid();
                updateBookingsTable();

                JOptionPane.showMessageDialog(dialog, "Payment Approved! Booking Confirmation ID: " + bookingId, "Reservation Approved", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            });
            timer.setRepeats(false);
            timer.start();
        });

        dialog.setVisible(true);
    }

    private void showBookingDetails(int roomNumber) {
        Reservation res = null;
        for (Reservation r : bookings) {
            if (r.getRoomNumber() == roomNumber) {
                res = r;
                break;
            }
        }
        if (res == null) return;

        JDialog dialog = new JDialog(this, "Room " + roomNumber + " Booking Details", true);
        dialog.setSize(380, 240);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(CARD_COLOR);
        dialog.setLayout(new GridLayout(6, 1, 8, 8));
        dialog.getRootPane().setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLbl = new JLabel("Reservation ID: " + res.getId());
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(TEXT_COLOR);
        dialog.add(titleLbl);

        JLabel guestLbl = new JLabel("Guest: " + res.getGuestName());
        guestLbl.setFont(MAIN_FONT);
        guestLbl.setForeground(Color.LIGHT_GRAY);
        dialog.add(guestLbl);

        JLabel roomLbl = new JLabel("Room Number: " + res.getRoomNumber());
        roomLbl.setFont(MAIN_FONT);
        roomLbl.setForeground(Color.LIGHT_GRAY);
        dialog.add(roomLbl);

        JLabel nightsLbl = new JLabel("Nights Booked: " + res.getNights());
        nightsLbl.setFont(MAIN_FONT);
        nightsLbl.setForeground(Color.LIGHT_GRAY);
        dialog.add(nightsLbl);

        JLabel totalLbl = new JLabel("Payment Settled: " + String.format("$%.2f", res.getTotalPaid()));
        totalLbl.setFont(BOLD_FONT);
        totalLbl.setForeground(ACCENT_GREEN);
        dialog.add(totalLbl);

        JButton cancelBtn = new JButton("Cancel Reservation");
        cancelBtn.setFont(BOLD_FONT);
        cancelBtn.setBackground(ACCENT_RED);
        cancelBtn.setForeground(Color.WHITE);
        final String bid = res.getId();
        cancelBtn.addActionListener(e -> {
            cancelReservation(bid);
            dialog.dispose();
        });
        dialog.add(cancelBtn);

        dialog.setVisible(true);
    }

    private void cancelReservation(String id) {
        Reservation toRemove = null;
        for (Reservation r : bookings) {
            if (r.getId().equalsIgnoreCase(id)) {
                toRemove = r;
                break;
            }
        }

        if (toRemove != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel reservation " + id + "?",
                    "Cancel Reservation", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                bookings.remove(toRemove);
                Room room = rooms.get(toRemove.getRoomNumber());
                if (room != null) {
                    room.setBooked(false);
                }
                saveDatabase();
                updateRoomsGrid();
                updateBookingsTable();
                JOptionPane.showMessageDialog(this, "Reservation cancelled successfully.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void saveDatabase() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Reservation r : bookings) {
                pw.println(r.getId() + ";" + r.getGuestName() + ";" + r.getRoomNumber() + ";" + r.getNights() + ";" + r.getTotalPaid());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to persist database state.", "File I/O Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDatabase() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 5) {
                    String id = parts[0];
                    String guest = parts[1];
                    int rNumber = Integer.parseInt(parts[2]);
                    int nights = Integer.parseInt(parts[3]);
                    double price = Double.parseDouble(parts[4]);

                    Reservation res = new Reservation(id, guest, rNumber, nights, price);
                    bookings.add(res);

                    Room room = rooms.get(rNumber);
                    if (room != null) {
                        room.setBooked(true);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new HotelReservationSystem().setVisible(true);
        });
    }
}
