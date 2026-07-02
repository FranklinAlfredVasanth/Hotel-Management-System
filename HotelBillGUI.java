package miniproject2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class HotelBillGUI extends JFrame {

    private static final double TAX_RATE = 0.02; // 2% tax
    private static final String HOTEL_NAME = "RAJ HOTEL (Non AC/AC) ";
    private static final String HOTEL_CONTACT = "0123-4567890";
    private static final String HOTEL_ADDRESS = "123 Hotel Lane, Sivakasi, Tamil Nadu, 626 005";
    private static final String HOTEL_EMAIL = "rajhotel@gmail.com";

    private JTextField roomNumberField;
    private JTextField durationField;
    private JTextField extensionField;
    private JTextField pricePerDayField;
    private JComboBox<String> serviceComboBox;

    public HotelBillGUI() {
        setTitle("Hotel Bill Calculator");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        JLabel roomNumberLabel = new JLabel("Room Number:");
        roomNumberLabel.setBounds(10, 30, 193, 40);
        getContentPane().add(roomNumberLabel);
        roomNumberField = new JTextField();
        roomNumberField.setBounds(213, 30, 163, 40);
        getContentPane().add(roomNumberField);

        JLabel durationLabel = new JLabel("Duration (in days):");
        durationLabel.setBounds(10, 80, 193, 40);
        getContentPane().add(durationLabel);
        durationField = new JTextField();
        durationField.setBounds(213, 80, 163, 40);
        getContentPane().add(durationField);

        JLabel extensionLabel = new JLabel("Extension (hours):");
        extensionLabel.setBounds(10, 130, 193, 40);
        getContentPane().add(extensionLabel);
        extensionField = new JTextField();
        extensionField.setBounds(213, 130, 163, 40);
        getContentPane().add(extensionField);

        JLabel priceLabel = new JLabel("Price per Day (₹):");
        priceLabel.setBounds(10, 180, 193, 40);
        getContentPane().add(priceLabel);
        pricePerDayField = new JTextField();
        pricePerDayField.setBounds(213, 180, 163, 40);
        pricePerDayField.setEditable(false);
        getContentPane().add(pricePerDayField);

        JLabel serviceLabel = new JLabel("Extra Service:");
        serviceLabel.setBounds(10, 230, 193, 40);
        getContentPane().add(serviceLabel);

        String[] services = {"None", "Room Service", "Laundry", "Spa", "Airport Transfer"};
        serviceComboBox = new JComboBox<>(services);
        serviceComboBox.setBounds(213, 230, 163, 40);
        getContentPane().add(serviceComboBox);

        JButton calculateButton = new JButton("Calculate Bill");
        calculateButton.setBounds(400, 300, 163, 68);
        getContentPane().add(calculateButton);

        JButton fetchButton = new JButton("Fetch Details");
        fetchButton.setBounds(10, 300, 163, 68);
        getContentPane().add(fetchButton);

        calculateButton.addActionListener(e -> calculateBill());
        fetchButton.addActionListener(e -> fetchRoomPrice());
    }

    private void fetchRoomPrice() {
        String roomNumberInput = roomNumberField.getText().trim();

        if (roomNumberInput.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the room number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int roomNumber;
        try {
            roomNumber = Integer.parseInt(roomNumberInput);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid room number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "admin123")) {
            String priceQuery = "SELECT price FROM rooms WHERE room_number = ?";
            PreparedStatement priceStmt = conn.prepareStatement(priceQuery);
            priceStmt.setInt(1, roomNumber);
            ResultSet priceRs = priceStmt.executeQuery();

            if (priceRs.next()) {
                double pricePerDay = priceRs.getDouble("price");
                pricePerDayField.setText(String.valueOf(pricePerDay));

                String durationQuery = "SELECT check_in_date, check_out_date FROM bookings WHERE room_number = ?";
                PreparedStatement durationStmt = conn.prepareStatement(durationQuery);
                durationStmt.setInt(1, roomNumber);
                ResultSet durationRs = durationStmt.executeQuery();

                if (durationRs.next()) {
                    Timestamp checkIn = durationRs.getTimestamp("check_in_date");
                    Timestamp checkOut = durationRs.getTimestamp("check_out_date");

                    LocalDateTime in = checkIn.toLocalDateTime();
                    LocalDateTime out = checkOut.toLocalDateTime();

                    long minutes = ChronoUnit.MINUTES.between(in, out);
                    double totalDays = minutes / (60.0 * 24);
                    double roundedDays = Math.ceil(totalDays * 2) / 2.0;

                    durationField.setText(String.format("%.2f", roundedDays));
                } else {
                    JOptionPane.showMessageDialog(this, "No booking found for this room number.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "No room found for this room number.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculateBill() {
        String roomNumberInput = roomNumberField.getText().trim();
        String extensionInput = extensionField.getText().trim();
        String durationInput = durationField.getText().trim();

        int roomNumber;
        try {
            roomNumber = Integer.parseInt(roomNumberInput);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid room number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double durationDays;
        try {
            durationDays = Double.parseDouble(durationInput);
            if (durationDays <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid duration.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int extensionHours = 0;
        try {
            extensionHours = Integer.parseInt(extensionInput);
            if (extensionHours < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid extension hours.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selectedService = (String) serviceComboBox.getSelectedItem();
        double serviceCharge = switch (selectedService) {
            case "Room Service" -> 500.0;
            case "Laundry" -> 300.0;
            case "Spa" -> 1500.0;
            case "Airport Transfer" -> 1000.0;
            default -> 0.0;
        };

        double pricePerDay;
        try {
            pricePerDay = Double.parseDouble(pricePerDayField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid price per day.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double totalCost = pricePerDay * durationDays;
        double extensionCost = extensionHours * (pricePerDay / 24);
        double totalBill = totalCost + serviceCharge + extensionCost;
        double taxAmount = totalBill * TAX_RATE;
        double finalBill = totalBill + taxAmount;

        // Construct the bill details with a formatted layout
        String billDetails = 
            "------------------------------------------------------\n" +
            "             " + HOTEL_NAME + "\n" +
            "    " + HOTEL_ADDRESS + "\n" +
            "         Contact: " + HOTEL_CONTACT + "\n" +
            "        Email: " + HOTEL_EMAIL + "\n" +
            "------------------------------------------------------\n\n" +
            String.format("%-25s: %s\n", "Room Number", roomNumber) +"\n"+
            String.format("%-25s: %.2f days\n", "Duration", durationDays) +"\n"+
            String.format("%-25s: %d hours\n", "Extension", extensionHours) +"\n"+
            String.format("%-25s: %s\n", "Service", selectedService) +"\n"+
            String.format("%-25s: ₹%.2f\n", "Price per Day", pricePerDay) +"\n"+
            String.format("%-25s: ₹%.2f\n", "Total Cost", totalCost) +"\n"+
            String.format("%-25s: ₹%.2f\n", "Extension Cost", extensionCost) +"\n"+
            String.format("%-25s: ₹%.2f\n", "Tax (2%)", taxAmount) + "\n\n\n\n"+
            "------------------------------------------------------\n" +
            String.format("%-25s: ₹%.2f\n", "Total Bill", finalBill) +
            "------------------------------------------------------\n";

        // Create a new frame for bill output in a paper-like format
        JFrame billFrame = new JFrame("Bill Details");
        billFrame.setSize(400, 600);
        billFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea billTextArea = new JTextArea(billDetails);
        billTextArea.setEditable(false);
        billTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12)); // Set the font to monospaced for a paper-like look
        billTextArea.setLineWrap(true);
        billTextArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(billTextArea);
        billFrame.add(scrollPane);
        billFrame.setVisible(true);

        // Optionally, you can add functionality to print this bill (optional)
        // For example, you could add a button to print this bill.
        // You can use the Java PrintService API to send this to the printer.

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "admin123")) {
            String insertHousekeepingQuery = "INSERT INTO housekeeping (room_number) VALUES (?)";
            PreparedStatement insertHousekeepingStmt = conn.prepareStatement(insertHousekeepingQuery);
            insertHousekeepingStmt.setInt(1, roomNumber);
            insertHousekeepingStmt.executeUpdate();

            String deleteBookingQuery = "DELETE FROM bookings WHERE room_number = ?";
            PreparedStatement deleteBookingStmt = conn.prepareStatement(deleteBookingQuery);
            deleteBookingStmt.setInt(1, roomNumber);
            deleteBookingStmt.executeUpdate();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        moveToLaundry(roomNumber);
    }

    private void moveToLaundry(int roomNumber) {
        String selectAssignedItemsSQL = "SELECT item_name, quantity FROM room_assigned_items WHERE room_number = ?";
        String checkLaundrySQL = "SELECT quantity FROM laundry WHERE item_name = ?";
        String updateLaundrySQL = "UPDATE laundry SET quantity = quantity + ? WHERE item_name = ?";
        String insertLaundrySQL = "INSERT INTO laundry (item_name, quantity) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "admin123");
             PreparedStatement selectAssignedStmt = conn.prepareStatement(selectAssignedItemsSQL);
             PreparedStatement checkStmt = conn.prepareStatement(checkLaundrySQL);
             PreparedStatement updateStmt = conn.prepareStatement(updateLaundrySQL);
             PreparedStatement insertStmt = conn.prepareStatement(insertLaundrySQL)) {

            selectAssignedStmt.setInt(1, roomNumber);
            ResultSet rs = selectAssignedStmt.executeQuery();

            while (rs.next()) {
                String itemName = rs.getString("item_name");
                int quantity = rs.getInt("quantity");

                checkStmt.setString(1, itemName);
                ResultSet checkRs = checkStmt.executeQuery();

                if (checkRs.next()) {
                    updateStmt.setInt(1, quantity);
                    updateStmt.setString(2, itemName);
                    updateStmt.executeUpdate();
                } else {
                    insertStmt.setString(1, itemName);
                    insertStmt.setInt(2, quantity);
                    insertStmt.executeUpdate();
                }
            }

            String deleteAssignedItemsSQL = "DELETE FROM room_assigned_items WHERE room_number = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteAssignedItemsSQL)) {
                deleteStmt.setInt(1, roomNumber);
                deleteStmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Items moved to laundry successfully!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error moving items to laundry: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HotelBillGUI gui = new HotelBillGUI();
            gui.setVisible(true);
        });
    }
}
