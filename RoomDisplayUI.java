package miniproject2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;

public class RoomDisplayUI extends JFrame {

    private JComboBox<String> roomTypeCombo;
    private JComboBox<Integer> roomNumberCombo;
    private JLabel imageLabel, detailLabel;
    private JButton prevButton, nextButton;

    private java.util.List<Integer> roomNumbersForType = new ArrayList<>();
    private int currentRoomIndex = -1;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "admin123";

    public RoomDisplayUI() {
        setTitle("Room Viewer");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top filter panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        roomTypeCombo = new JComboBox<>();
        roomNumberCombo = new JComboBox<>();
        topPanel.add(new JLabel("Room Type:"));
        topPanel.add(roomTypeCombo);
        topPanel.add(new JLabel("Room Number:"));
        topPanel.add(roomNumberCombo);
        add(topPanel, BorderLayout.NORTH);

        // Center layout with image and detail panel
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        imageLabel = new JLabel("No Image", SwingConstants.CENTER);
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        centerPanel.add(imageLabel);

        detailLabel = new JLabel("<html><h2>Room Details</h2></html>");
        detailLabel.setVerticalAlignment(JLabel.TOP);
        centerPanel.add(detailLabel);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom navigation panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        prevButton = new JButton("Previous Room");
        nextButton = new JButton("Next Room");
        bottomPanel.add(prevButton);
        bottomPanel.add(nextButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load initial room types
        fetchRoomTypes();

        // ComboBox action listeners
        roomTypeCombo.addActionListener(e -> {
            String selectedType = (String) roomTypeCombo.getSelectedItem();
            if (selectedType != null) fetchRoomNumbers(selectedType);
        });

        roomNumberCombo.addActionListener(e -> {
            Integer selectedRoom = (Integer) roomNumberCombo.getSelectedItem();
            if (selectedRoom != null) {
                currentRoomIndex = roomNumbersForType.indexOf(selectedRoom);
                displayRoomDetailsByIndex(currentRoomIndex);
            }
        });

        // Button listeners
        prevButton.addActionListener(e -> showPreviousRoom());
        nextButton.addActionListener(e -> showNextRoom());
    }

    private void fetchRoomTypes() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT room_type FROM rooms")) {

            while (rs.next()) {
                roomTypeCombo.addItem(rs.getString("room_type"));
            }

        } catch (SQLException e) {
            showError("Error fetching room types: " + e.getMessage());
        }
    }

    private void fetchRoomNumbers(String roomType) {
        roomNumberCombo.removeAllItems();
        roomNumbersForType.clear();
        String sql = "SELECT room_number FROM rooms WHERE room_type = ? ORDER BY room_number";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, roomType);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int roomNum = rs.getInt("room_number");
                roomNumberCombo.addItem(roomNum);
                roomNumbersForType.add(roomNum);
            }

            if (!roomNumbersForType.isEmpty()) {
                currentRoomIndex = 0;
                displayRoomDetailsByIndex(currentRoomIndex);
                roomNumberCombo.setSelectedItem(roomNumbersForType.get(0));
            }

        } catch (SQLException e) {
            showError("Error fetching room numbers: " + e.getMessage());
        }
    }

    private void displayRoomDetailsByIndex(int index) {
        if (index >= 0 && index < roomNumbersForType.size()) {
            int roomNumber = roomNumbersForType.get(index);
            displayRoomDetails(roomNumber);
        }
    }

    private void showNextRoom() {
        if (currentRoomIndex < roomNumbersForType.size() - 1) {
            currentRoomIndex++;
            roomNumberCombo.setSelectedItem(roomNumbersForType.get(currentRoomIndex));
        } else {
            JOptionPane.showMessageDialog(this, "This is the last room of this type.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showPreviousRoom() {
        if (currentRoomIndex > 0) {
            currentRoomIndex--;
            roomNumberCombo.setSelectedItem(roomNumbersForType.get(currentRoomIndex));
        } else {
            JOptionPane.showMessageDialog(this, "This is the first room of this type.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void displayRoomDetails(int roomNumber) {
        String sql = "SELECT * FROM rooms WHERE room_number = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String type = rs.getString("room_type");
                int capacity = rs.getInt("capacity");
                String features = rs.getString("with_features");
                String ac = rs.getString("ac_nonac");
                String status = rs.getString("status");
                int price = rs.getInt("price");

                detailLabel.setText("<html>"
                        + "<h2>Room " + roomNumber + " </h2>"
                        + "<table border='1' cellpadding='5' cellspacing='0'>"
                        + "<tr><td><b>Type</b></td><td>" + type + "</td></tr>"
                        + "<tr><td><b>Capacity</b></td><td>" + capacity + "</td></tr>"
                        + "<tr><td><b>AC/Non-AC</b></td><td>" + ac + "</td></tr>"
                        + "<tr><td><b>Status</b></td><td>" + status + "</td></tr>"
                        + "<tr><td><b>Features</b></td><td>" + (features != null ? features : "-") + "</td></tr>"
                        + "<tr><td><b>Price</b></td><td>₹" + price + "</td></tr>"
                        + "</table></html>");

                loadImage(roomNumber);
            }

        } catch (SQLException e) {
            showError("Error loading room details: " + e.getMessage());
        }
    }

    private void loadImage(int roomNumber) {
        String path = "D:/eclipse/miniproject1/src/room_images/" + roomNumber + ".jpg";
        ImageIcon icon = new ImageIcon(path);

        if (icon.getIconWidth() == -1) {
            imageLabel.setText("No Image Found");
            imageLabel.setIcon(null);
        } else {
            imageLabel.setText("");
            Image image = icon.getImage().getScaledInstance(400, 350, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(image));
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RoomDisplayUI ui = new RoomDisplayUI();
            ui.setVisible(true);
        });
    }
}
