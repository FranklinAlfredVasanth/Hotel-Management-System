package miniproject2;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminPage extends JFrame {
    private static final String URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "admin123";

    private JTextField roomNumberField, roomTypeField, capacityField, featuresField, priceField;
    private JComboBox<String> acComboBox, statusComboBox;
    private JTable roomsTable;

    public AdminPage() {
        setTitle("🏨 Admin Room Management");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        // ===== Form Panel =====
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Room Details",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 16)));

        formPanel.add(new JLabel("Room Number:"));
        roomNumberField = new JTextField();
        formPanel.add(roomNumberField);

        formPanel.add(new JLabel("Room Type:"));
        roomTypeField = new JTextField();
        formPanel.add(roomTypeField);

        formPanel.add(new JLabel("Capacity:"));
        capacityField = new JTextField();
        formPanel.add(capacityField);

        formPanel.add(new JLabel("Features:"));
        featuresField = new JTextField();
        formPanel.add(featuresField);

        formPanel.add(new JLabel("AC / Non-AC:"));
        acComboBox = new JComboBox<>(new String[]{"AC", "Non-AC"});
        formPanel.add(acComboBox);

        formPanel.add(new JLabel("Status:"));
        statusComboBox = new JComboBox<>(new String[]{"available", "occupied"});
        formPanel.add(statusComboBox);

        formPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        formPanel.add(priceField);

        // ===== Buttons =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton insertBtn = new JButton("Insert");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");

        insertBtn.addActionListener(e -> insertRoom());
        updateBtn.addActionListener(e -> updateRoom());
        deleteBtn.addActionListener(e -> deleteRoom());

        buttonPanel.add(insertBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);

        // ===== Room Table =====
        roomsTable = createRoomsTable();
        JScrollPane tableScrollPane = new JScrollPane(roomsTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("All Rooms"));

        // ===== Time Slots =====
     /*   JScrollPane timeSlotScrollPane = new JScrollPane(createTimeSlotsList());
        timeSlotScrollPane.setPreferredSize(new Dimension(200, 0));
        timeSlotScrollPane.setBorder(BorderFactory.createTitledBorder("Mini Hall Time Slots"));
*/
        // ===== Add Panels =====
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);
        add(tableScrollPane, BorderLayout.CENTER);
   //     add(timeSlotScrollPane, BorderLayout.EAST);

        // Set Nimbus look
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception ignored) {}
    }

    private JTable createRoomsTable() {
        String[] columns = {"Room Number", "Room Type", "Capacity", "Features", "AC/Non-AC",  "Price"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);

        try (Connection conn = connect()) {
            String query = "SELECT room_number,room_type,capacity,with_features,ac_nonac,price FROM rooms";
            ResultSet rs = conn.createStatement().executeQuery(query);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("room_number"),
                        rs.getString("room_type"),
                        rs.getInt("capacity"),
                        rs.getString("with_features"),
                        rs.getString("ac_nonac"),
                       // rs.getString("status"),
                        rs.getInt("price")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return table;
    }

/*    private JList<String> createTimeSlotsList() {
        String[] slots = {
            "9:00 AM - 1:00 PM", "12:00 PM - 4:00 PM",
            "3:00 PM - 7:00 PM", "4:00 PM - 8:00 PM",
            "5:00 PM - 9:00 PM"
        };
        JList<String> list = new JList<>(slots);
        list.setFont(new Font("Arial", Font.PLAIN, 14));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return list;
    }
*/
    private void insertRoom() {
        try (Connection conn = connect()) {
            String query = "INSERT INTO rooms (room_number, room_type, capacity, with_features, ac_nonac, status, price) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Integer.parseInt(roomNumberField.getText()));
            stmt.setString(2, roomTypeField.getText());
            stmt.setInt(3, Integer.parseInt(capacityField.getText()));
            stmt.setString(4, featuresField.getText());
            stmt.setString(5, (String) acComboBox.getSelectedItem());
            stmt.setString(6, (String) statusComboBox.getSelectedItem());
            stmt.setInt(7, Integer.parseInt(priceField.getText()));
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Room inserted successfully.");
            clearFormFields();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Insert Error: " + ex.getMessage());
        }
    }

    private void updateRoom() {
        try (Connection conn = connect()) {
            String checkQuery = "SELECT room_id FROM rooms WHERE room_number = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, Integer.parseInt(roomNumberField.getText()));
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                String updateQuery = "UPDATE rooms SET room_type=?, capacity=?, with_features=?, ac_nonac=?, status=?, price=? WHERE room_number=?";
                PreparedStatement stmt = conn.prepareStatement(updateQuery);
                stmt.setString(1, roomTypeField.getText());
                stmt.setInt(2, Integer.parseInt(capacityField.getText()));
                stmt.setString(3, featuresField.getText());
                stmt.setString(4, (String) acComboBox.getSelectedItem());
                stmt.setString(5, (String) statusComboBox.getSelectedItem());
                stmt.setInt(6, Integer.parseInt(priceField.getText()));
                stmt.setInt(7, Integer.parseInt(roomNumberField.getText()));
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "✅ Room updated successfully.");
                clearFormFields();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Room not found!");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Update Error: " + ex.getMessage());
        }
    }

    private void deleteRoom() {
        try (Connection conn = connect()) {
            String checkQuery = "SELECT room_id FROM rooms WHERE room_number = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, Integer.parseInt(roomNumberField.getText()));
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                String deleteQuery = "DELETE FROM rooms WHERE room_number = ?";
                PreparedStatement stmt = conn.prepareStatement(deleteQuery);
                stmt.setInt(1, Integer.parseInt(roomNumberField.getText()));
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "✅ Room deleted successfully.");
                clearFormFields();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Room not found!");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Delete Error: " + ex.getMessage());
        }
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) roomsTable.getModel();
        model.setRowCount(0); // clear existing rows
        try (Connection conn = connect()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM rooms");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("room_number"),
                        rs.getString("room_type"),
                        rs.getInt("capacity"),
                        rs.getString("with_features"),
                        rs.getString("ac_nonac"),
                        rs.getString("status"),
                        rs.getInt("price")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearFormFields() {
        roomNumberField.setText("");
        roomTypeField.setText("");
        capacityField.setText("");
        featuresField.setText("");
        priceField.setText("");
        acComboBox.setSelectedIndex(0);
        statusComboBox.setSelectedIndex(0);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdminPage().setVisible(true);
        });
    }
}
