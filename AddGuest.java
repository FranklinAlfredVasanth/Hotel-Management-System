package miniproject2;

import javax.swing.*;

import miniproject1.page2;

import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

public class AddGuest extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "admin123";

    private JTextField roomIdField, nameField, contactNumberField, emailField, idProofNumberField, durationField;
    private JSpinner checkInDateSpinner, checkOutDateSpinner;
    private JLabel durationLabel;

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

    public AddGuest() {
        setTitle("Guest - Room Booking ");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(10, 2, 1, 1));

        formPanel.add(new JLabel("Room No. :"));
        roomIdField = new JTextField();
        formPanel.add(roomIdField);

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Contact Number:"));
        contactNumberField = new JTextField();
        formPanel.add(contactNumberField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        IDProof[] idProofs = {
            new IDProof("Passport", "Must be 8-15 characters"),
            new IDProof("Driver's License", "Must be 6-10 characters"),
            new IDProof("Aadhar Card", "Must be 12 digits")
        };

        JComboBox<IDProof> idProofComboBox = new JComboBox<>(idProofs);
        formPanel.add(new JLabel("ID Proof:"));
        formPanel.add(idProofComboBox);

        formPanel.add(new JLabel("ID Proof Number:"));
        idProofNumberField = new JTextField();
        formPanel.add(idProofNumberField);

        formPanel.add(new JLabel("Stay Duration (e.g., 12h or 1.5d):"));
        durationField = new JTextField();
        formPanel.add(durationField);

        formPanel.add(new JLabel("Check-in Date:"));
        checkInDateSpinner = new JSpinner(new SpinnerDateModel());
        checkInDateSpinner.setEditor(new JSpinner.DateEditor(checkInDateSpinner, "yyyy-MM-dd HH:mm"));
        formPanel.add(checkInDateSpinner);

        formPanel.add(new JLabel("Check-out Date:"));
        checkOutDateSpinner = new JSpinner(new SpinnerDateModel());
        checkOutDateSpinner.setEditor(new JSpinner.DateEditor(checkOutDateSpinner, "yyyy-MM-dd HH:mm"));
        formPanel.add(checkOutDateSpinner);

        formPanel.add(new JLabel("Duration:"));
        durationLabel = new JLabel("0 days");
        formPanel.add(durationLabel);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton submitButton = new JButton("Add Guest");
        buttonPanel.add(submitButton);

        // Add the form panel and the button panel to the main window
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> addGuestToDatabase(idProofComboBox));

        checkInDateSpinner.addChangeListener(e -> updateDuration());
        durationField.addActionListener(e -> updateCheckOutDateBasedOnDuration());
    }

    private void updateDuration() {
        java.util.Date checkInDate = (java.util.Date) checkInDateSpinner.getValue();
        java.util.Date checkOutDate = (java.util.Date) checkOutDateSpinner.getValue();

        if (checkInDate != null && checkOutDate != null) {
            long durationInMillis = checkOutDate.getTime() - checkInDate.getTime();

            // If the duration is less than 24 hours, calculate in hours
            if (durationInMillis < TimeUnit.DAYS.toMillis(1)) {
                long durationInHours = TimeUnit.MILLISECONDS.toHours(durationInMillis);
                durationLabel.setText(durationInHours + " hours");
            } else {
                long durationInDays = TimeUnit.MILLISECONDS.toDays(durationInMillis);
                durationLabel.setText(durationInDays + " days");
            }
        }
    }

    private void updateCheckOutDateBasedOnDuration() {
        String durationText = durationField.getText().trim();

        if (durationText.isEmpty()) return;

        try {
            java.util.Date checkInDate = (java.util.Date) checkInDateSpinner.getValue();
            if (checkInDate == null) return;

            long checkOutTime = checkInDate.getTime();
            double duration = 0;

            // Check if the duration is in hours
            if (durationText.endsWith("h") || durationText.endsWith("H")) {
                // It's in hours
                duration = Double.parseDouble(durationText.substring(0, durationText.length() - 1));

                // Validate that the hours are a multiple of 12
                if (duration % 12 != 0) {
                    JOptionPane.showMessageDialog(this, "Duration in hours must be a multiple of 12 hours.");
                    return;
                }

                checkOutTime += TimeUnit.HOURS.toMillis((long) duration);

            } else if (durationText.endsWith("d") || durationText.endsWith("D")) {
                // It's in days
                duration = Double.parseDouble(durationText.substring(0, durationText.length() - 1));

                // Validate that the fractional part is either .0 or .5
                double fractionalPart = duration % 1;
                if (fractionalPart != 0 && fractionalPart != 0.5) {
                    JOptionPane.showMessageDialog(this, "Duration in days must have a fractional part of .0 or .5 only (e.g., 1.5d, 2.0d).");
                    return;
                }

                checkOutTime += TimeUnit.DAYS.toMillis((long) duration);

                // Handle fractional days (e.g., 1.5d -> add 12 hours)
                if (fractionalPart != 0) {
                    checkOutTime += TimeUnit.HOURS.toMillis((long) (fractionalPart * 24));
                }

            } else {
                JOptionPane.showMessageDialog(this, "Please specify duration in hours (e.g., 12h) or days (e.g., 1.5d).");
                return;
            }

            // Set the calculated check-out date
            checkOutDateSpinner.setValue(new java.util.Date(checkOutTime));

            // Update the duration label
            updateDuration();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid duration format. Please use the correct format (e.g., 12h or 1.5d).");
        }
    }

    private void addGuestToDatabase(JComboBox<IDProof> idProofComboBox) {
        String roomId = roomIdField.getText();
        String name = nameField.getText();
        String contactNumber = contactNumberField.getText();
        String email = emailField.getText();
        IDProof selectedProof = (IDProof) idProofComboBox.getSelectedItem();
        String idProofNumber = idProofNumberField.getText();

        if (roomId.isEmpty() || name.isEmpty() || contactNumber.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        if (!contactNumber.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits.");
            return;
        }

        String emailPattern = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        if (!email.matches(emailPattern)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
            return;
        }

        // ID Proof validation
        // Add your validation code for passport, driver’s license, and Aadhar Card as shown in your original code

        String guestInsertQuery = "INSERT INTO guests (name, contact_number, email, id_proof, id_proof_number) VALUES (?, ?, ?, ?, ?)";
        String bookingInsertQuery = "INSERT INTO bookings (guest_id, room_id, room_number, check_in_date, check_out_date, duration) VALUES (?, ?, ?, ?, ?, ?)";
        String getRoomIdQuery = "SELECT room_id, room_number FROM rooms WHERE room_number = ?";

        try (Connection connection = connect();
             PreparedStatement guestStmt = connection.prepareStatement(guestInsertQuery, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement getRoomIdStmt = connection.prepareStatement(getRoomIdQuery);
             PreparedStatement bookingStmt = connection.prepareStatement(bookingInsertQuery)) {

            guestStmt.setString(1, name);
            guestStmt.setString(2, contactNumber);
            guestStmt.setString(3, email);
            guestStmt.setString(4, selectedProof.getType());
            guestStmt.setString(5, idProofNumber);
            int guestRows = guestStmt.executeUpdate();

            if (guestRows == 0) {
                JOptionPane.showMessageDialog(this, "Failed to insert guest.");
                return;
            }

            // Get generated guest_id
            int guestId;
            try (ResultSet rs = guestStmt.getGeneratedKeys()) {
                if (rs.next()) {
                    guestId = rs.getInt(1);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to retrieve guest ID.");
                    return;
                }
            }

            // Get room_id and room_number
            getRoomIdStmt.setString(1, roomId);
            ResultSet roomResult = getRoomIdStmt.executeQuery();

            if (roomResult.next()) {
                int roomIdDb = roomResult.getInt("room_id");
                String roomNumber = roomResult.getString("room_number");

                // Prepare dates and duration
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                String checkInDateStr = sdf.format(checkInDateSpinner.getValue());
                String checkOutDateStr = sdf.format(checkOutDateSpinner.getValue());
                String durationStr = durationField.getText().trim();

                bookingStmt.setInt(1, guestId);         // guest_id
                bookingStmt.setInt(2, roomIdDb);        // room_id
                bookingStmt.setString(3, roomNumber);   // room_number
                bookingStmt.setString(4, checkInDateStr);
                bookingStmt.setString(5, checkOutDateStr);
                bookingStmt.setString(6, durationStr);

                int bookingRows = bookingStmt.executeUpdate();
                if (bookingRows > 0) {
                    JOptionPane.showMessageDialog(this, "Guest and booking added successfully!");
                    clearFields();
                    try {
    					calcander frame = new calcander();
    					frame.createAndShowGUI(); 
    				} catch (Exception e) {
    					e.printStackTrace();
    				}
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to insert booking.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Room number not found in database.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    private void clearFields() {
        roomIdField.setText("");
        nameField.setText("");
        contactNumberField.setText("");
        emailField.setText("");
        checkInDateSpinner.setValue(new java.util.Date());
        checkOutDateSpinner.setValue(new java.util.Date());
    }

    private static Connection connect() {
        Connection connection = null;
        try {
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
        return connection;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AddGuest frame = new AddGuest();
            frame.setVisible(true);
        });
    }
}
