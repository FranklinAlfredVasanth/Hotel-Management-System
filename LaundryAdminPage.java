package miniproject2;


import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LaundryAdminPage extends JFrame {
    private static final String URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "admin123";

    private JTextField itemNameField, quantityField;
    private JTable laundryTable;

    public LaundryAdminPage() {
        setTitle("🧺 Admin Laundry Management");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        // ===== Form Panel =====
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Laundry Item Details",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 16)));

        formPanel.add(new JLabel("Item Name:"));
        itemNameField = new JTextField();
        formPanel.add(itemNameField);

        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        formPanel.add(quantityField);

        // ===== Buttons =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton insertBtn = new JButton("Insert");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");

        insertBtn.addActionListener(e -> insertLaundryItem());
        updateBtn.addActionListener(e -> updateLaundryItem());
        deleteBtn.addActionListener(e -> deleteLaundryItem());

        buttonPanel.add(insertBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);

        // ===== Laundry Item Table =====
        laundryTable = createLaundryTable();
        JScrollPane tableScrollPane = new JScrollPane(laundryTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("All Laundry Items"));

        // ===== Add Panels =====
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);
        add(tableScrollPane, BorderLayout.CENTER);

        // Set Nimbus look
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception ignored) {}
    }

    private JTable createLaundryTable() {
        String[] columns = {"Laundry ID", "Item Name", "Quantity"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);

        try (Connection conn = connect()) {
            String query = "SELECT id, item_name, quantity FROM housekeeping_inventory";
            ResultSet rs = conn.createStatement().executeQuery(query);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return table;
    }

    private void insertLaundryItem() {
        try (Connection conn = connect()) {
            String query = "INSERT INTO housekeeping_inventory (item_name, quantity) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, itemNameField.getText());
            stmt.setInt(2, Integer.parseInt(quantityField.getText()));
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Laundry item inserted successfully.");
            clearFormFields();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Insert Error: " + ex.getMessage());
        }
    }

    private void updateLaundryItem() {
        try (Connection conn = connect()) {
            String updateQuery = "UPDATE housekeeping_inventory SET item_name = ?, quantity = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(updateQuery);
            stmt.setString(1, itemNameField.getText());
            stmt.setInt(2, Integer.parseInt(quantityField.getText()));
            stmt.setInt(3, getSelectedLaundryId());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Laundry item updated successfully.");
            clearFormFields();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Update Error: " + ex.getMessage());
        }
    }

    private void deleteLaundryItem() {
        try (Connection conn = connect()) {
            String deleteQuery = "DELETE FROM housekeeping_inventory WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(deleteQuery);
            stmt.setInt(1, getSelectedLaundryId());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Laundry item deleted successfully.");
            clearFormFields();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "❌ Delete Error: " + ex.getMessage());
        }
    }

    private int getSelectedLaundryId() {
        int row = laundryTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a laundry item to update/delete.");
            return -1;
        }
        return (int) laundryTable.getValueAt(row, 0); // Get the laundry_id from the selected row
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) laundryTable.getModel();
        model.setRowCount(0); // clear existing rows
        try (Connection conn = connect()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM laundry_items");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearFormFields() {
        itemNameField.setText("");
        quantityField.setText("");
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LaundryAdminPage().setVisible(true);
        });
    }
}

