package miniproject2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AssignItemToRoom extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "admin123";

    private JTextField itemNameField, quantityField, roomNumberField;
    private JButton assignButton;

    public AssignItemToRoom() {
        setTitle("Assign Item to Room");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2));

        panel.add(new JLabel("Item Name:"));
        itemNameField = new JTextField();
        panel.add(itemNameField);

        panel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        panel.add(quantityField);

        panel.add(new JLabel("Room Number:"));
        roomNumberField = new JTextField();
        panel.add(roomNumberField);

        assignButton = new JButton("Assign to Room");
        assignButton.addActionListener(this::assignToRoom);
        panel.add(assignButton);

        add(panel);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void assignToRoom(ActionEvent e) {
        String itemName = itemNameField.getText();
        int quantity;
        int roomNumber;

        try {
            quantity = Integer.parseInt(quantityField.getText());
            roomNumber = Integer.parseInt(roomNumberField.getText());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid quantity and room number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String checkBookingSql = "SELECT * FROM bookings WHERE room_number = ? AND NOW() BETWEEN check_in_date AND check_out_date";
        String checkInventorySql = "SELECT quantity FROM housekeeping_inventory WHERE item_name = ?";
        String assignSql = "INSERT INTO room_assigned_items (room_number, item_name, quantity) VALUES (?, ?, ?)";
        String updateInventorySql = "UPDATE housekeeping_inventory SET quantity = quantity - ? WHERE item_name = ?";

        try (Connection conn = getConnection();
             PreparedStatement checkBookingStmt = conn.prepareStatement(checkBookingSql);
             PreparedStatement checkInventoryStmt = conn.prepareStatement(checkInventorySql)) {

            // Check if room is currently booked
            checkBookingStmt.setInt(1, roomNumber);
            ResultSet bookingRs = checkBookingStmt.executeQuery();

            if (!bookingRs.next()) {
                JOptionPane.showMessageDialog(this, "Room is not currently booked. Cannot assign items.");
                return;
            }

            // Check inventory for the item and quantity
            checkInventoryStmt.setString(1, itemName);
            ResultSet inventoryRs = checkInventoryStmt.executeQuery();

            if (!inventoryRs.next()) {
                JOptionPane.showMessageDialog(this, "Item not found in inventory.", "Inventory Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int availableQty = inventoryRs.getInt("quantity");
            if (availableQty < quantity) {
                JOptionPane.showMessageDialog(this, "Insufficient quantity in inventory.\nAvailable: " + availableQty, "Inventory Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Proceed with assignment
            try (PreparedStatement assignStmt = conn.prepareStatement(assignSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateInventorySql)) {

                assignStmt.setInt(1, roomNumber);
                assignStmt.setString(2, itemName);
                assignStmt.setInt(3, quantity);
                assignStmt.executeUpdate();

                updateStmt.setInt(1, quantity);
                updateStmt.setString(2, itemName);
                updateStmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Item assigned to room successfully!");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error assigning item to room: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AssignItemToRoom frame = new AssignItemToRoom();
            frame.setVisible(true);
        });
    }
}