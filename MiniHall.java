package miniproject2;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class MiniHall extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "admin123";

    private JTextField nameField, contactNumberField, idProofNumberField;
    private JTextField startTimeField, endTimeField;
    private JSpinner programDateSpinner;
    private JComboBox<IDProof> idProofComboBox;

    // IDProof class to represent different ID Proof types
    public static class IDProof {
        private String type;
        private String constraint;

        public IDProof(String type, String constraint) {
            this.type = type;
            this.constraint = constraint;
        }

        public String getType() {
            return type;
        }

        public String getConstraint() {
            return constraint;
        }

        @Override
        public String toString() {
            return type;
        }
    }

    public MiniHall() {
        setTitle("Mini Hall Booking");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(9, 2, 1, 1));

        Font labelFont = new Font("Arial", Font.PLAIN, 18);
        Font inputFont = new Font("Arial", Font.PLAIN, 16);

        formPanel.add(createLabel("Name:", labelFont));
        nameField = new JTextField();
        nameField.setFont(inputFont);
        formPanel.add(nameField);

        formPanel.add(createLabel("Contact Number:", labelFont));
        contactNumberField = new JTextField();
        contactNumberField.setFont(inputFont);
        formPanel.add(contactNumberField);

        IDProof[] idProofs = {
            new IDProof("Passport", "Must be 8-15 characters"),
            new IDProof("Driver's License", "Must be 6-10 characters"),
            new IDProof("Aadhar Card", "Must be 12 digits")
        };

        formPanel.add(createLabel("ID Proof:", labelFont));
        idProofComboBox = new JComboBox<>(idProofs);
        formPanel.add(idProofComboBox);

        formPanel.add(createLabel("ID Proof Number:", labelFont));
        idProofNumberField = new JTextField();
        idProofNumberField.setFont(inputFont);
        formPanel.add(idProofNumberField);

        formPanel.add(createLabel("Start Time (HH:mm):", labelFont));
        startTimeField = new JTextField();
        startTimeField.setFont(inputFont);
        formPanel.add(startTimeField);

        formPanel.add(createLabel("End Time (HH:mm):", labelFont));
        endTimeField = new JTextField();
        endTimeField.setFont(inputFont);
        formPanel.add(endTimeField);

        formPanel.add(createLabel("Program Date:", labelFont));
        programDateSpinner = new JSpinner(new SpinnerDateModel());
        programDateSpinner.setEditor(new JSpinner.DateEditor(programDateSpinner, "yyyy-MM-dd"));
        formPanel.add(programDateSpinner);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton submitButton = new JButton("Book Mini Hall");
        buttonPanel.add(submitButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {
            String startTime = startTimeField.getText().trim();
            String endTime = endTimeField.getText().trim();
            addBookingToDatabase(startTime, endTime);
        });
    }

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private void addBookingToDatabase(String startTime, String endTime) {
        String name = nameField.getText();
        String contactNumber = contactNumberField.getText();
        String idProofNumber = idProofNumberField.getText();
        IDProof selectedProof = (IDProof) idProofComboBox.getSelectedItem();

        // Validating fields
        if (name.isEmpty() || contactNumber.isEmpty() || idProofNumber.isEmpty() || startTime.isEmpty() || endTime.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        if (!contactNumber.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits.");
            return;
        }

        // ID Proof validation
        if (selectedProof.getType().equals("Passport")) {
            if (idProofNumber.length() < 8 || idProofNumber.length() > 15) {
                JOptionPane.showMessageDialog(this, "Passport number must be between 8 and 15 characters.");
                return;
            }
        } else if (selectedProof.getType().equals("Driver's License")) {
            if (idProofNumber.length() < 6 || idProofNumber.length() > 10) {
                JOptionPane.showMessageDialog(this, "Driver's License number must be between 6 and 10 characters.");
                return;
            }
        } else if (selectedProof.getType().equals("Aadhar Card")) {
            if (idProofNumber.length() != 12) {
                JOptionPane.showMessageDialog(this, "Aadhar Card number must be exactly 12 digits.");
                return;
            }
        }

        // Validate time format and logic
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
        timeFormat.setLenient(false);
        java.util.Date start, end;
        try {
            start = timeFormat.parse(startTime);
            end = timeFormat.parse(endTime);
            if (!end.after(start)) {
                JOptionPane.showMessageDialog(this, "End time must be after start time.");
                return;
            }

            // Optional: Check max duration (e.g., 4 hours)
            long durationMillis = end.getTime() - start.getTime();
            long hours = durationMillis / (1000 * 60 * 60);
            if (hours > 4) {
                JOptionPane.showMessageDialog(this, "Booking duration can't exceed 4 hours.");
                return;
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid time format. Please use HH:mm (e.g., 14:00).");
            return;
        }

        String timeSlot = startTime + " - " + endTime;

        // Get selected program date
        java.util.Date selectedDate = (java.util.Date) programDateSpinner.getValue();
        java.sql.Date sqlProgramDate = new java.sql.Date(selectedDate.getTime());

        // Check if date is today or future
        java.util.Date today = new java.util.Date();
        today = new java.sql.Date(today.getTime());
        if (sqlProgramDate.before(today)) {
            JOptionPane.showMessageDialog(this, "Program date cannot be in the past.");
            return;
        }

        // Insert to DB
        String insertQuery = "INSERT INTO mini_hall_bookings " +
                "(name, contact_number, id_proof, id_proof_number, time_slot, program_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = connect();
             PreparedStatement pstmt = connection.prepareStatement(insertQuery)) {

            pstmt.setString(1, name);
            pstmt.setString(2, contactNumber);
            pstmt.setString(3, selectedProof.getType());
            pstmt.setString(4, idProofNumber);
            pstmt.setString(5, timeSlot);
            pstmt.setDate(6, sqlProgramDate);
            pstmt.setString(7, "occupied");

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Mini Hall booked for " + sqlProgramDate + " (" + timeSlot + ")");
                clearFields();
                try {
                    calcander frame = new calcander();
                    frame.createAndShowGUI();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Error booking mini hall.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        contactNumberField.setText("");
        idProofNumberField.setText("");
        startTimeField.setText("");
        endTimeField.setText("");
    }

    private static Connection connect() {
        try {
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MiniHall frame = new MiniHall();
            frame.setVisible(true);
        });
    }
}
