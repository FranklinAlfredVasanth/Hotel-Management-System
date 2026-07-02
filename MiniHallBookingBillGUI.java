package miniproject2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalTime;
import java.time.Duration;

public class MiniHallBookingBillGUI extends JFrame {

    private static final double TAX_RATE = 0.02; // 2% tax
    private static final String HOTEL_NAME = "RAJ Mini Hall";
    private static final String HOTEL_CONTACT = "0123-4567890";
    private static final String HOTEL_ADDRESS = "123 Mini Hall Lane, Sivakasi, Tamil Nadu, 626 005";
    private static final String HOTEL_EMAIL = "rajminihall@gmail.com";

    private JTextField customerNameField;
    private JTextField durationField;
    private JTextField extensionField;
    private JTextField pricePerHourField;
    private JComboBox<String> serviceComboBox;

    public MiniHallBookingBillGUI() {
        setTitle("Mini Hall Booking Bill Calculator");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        // Customer Name
        JLabel customerNameLabel = new JLabel("Customer Name:");
        customerNameLabel.setBounds(10, 30, 193, 40);
        getContentPane().add(customerNameLabel);
        customerNameField = new JTextField();
        customerNameField.setBounds(213, 30, 163, 40);
        getContentPane().add(customerNameField);

        // Duration (in hours)
        JLabel durationLabel = new JLabel("Duration (in hours):");
        durationLabel.setBounds(10, 130, 193, 40);
        getContentPane().add(durationLabel);
        durationField = new JTextField();
        durationField.setBounds(213, 130, 163, 40);
        getContentPane().add(durationField);

        // Extension (in hours)
        JLabel extensionLabel = new JLabel("Extension (hours):");
        extensionLabel.setBounds(10, 180, 193, 40);
        getContentPane().add(extensionLabel);
        extensionField = new JTextField();
        extensionField.setBounds(213, 180, 163, 40);
        getContentPane().add(extensionField);

        // Hall Price per Hour (readonly)
        JLabel priceLabel = new JLabel("Price per Hour (₹):");
        priceLabel.setBounds(10, 230, 193, 40);
        getContentPane().add(priceLabel);
        pricePerHourField = new JTextField();
        pricePerHourField.setBounds(213, 230, 163, 40);
        pricePerHourField.setEditable(false);
        getContentPane().add(pricePerHourField);

        // Extra Service Combo Box
        JLabel serviceLabel = new JLabel("Extra Service:");
        serviceLabel.setBounds(10, 280, 193, 40);
        getContentPane().add(serviceLabel);

        String[] services = {"None", "Catering", "Decoration", "Sound System", "Projector"};
        serviceComboBox = new JComboBox<>(services);
        serviceComboBox.setBounds(213, 280, 163, 40);
        getContentPane().add(serviceComboBox);

        // Calculate Button
        JButton calculateButton = new JButton("Calculate Bill");
        calculateButton.setBounds(400, 350, 163, 68);
        getContentPane().add(calculateButton);

        // Fetch Details Button
        JButton fetchButton = new JButton("Fetch Details");
        fetchButton.setBounds(10, 350, 163, 68);
        getContentPane().add(fetchButton);

        // Action Listener for Calculate Button
        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateBill();
            }
        });

        // Action Listener for Fetch Details Button
        fetchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fetchHallDetails();
            }
        });
    }

    private void fetchHallDetails() {
        String customerName = customerNameField.getText().trim();

        if (customerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the customer name.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Fetch from DB (price from `mini_halls` table and booking details from `mini_hall_bookings` table based on customer name)
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "admin123")) {
            // Fetch hall number and price from mini_halls table
            String hallQuery = "SELECT hall_number, price_per_hour FROM mini_halls " +
                                "JOIN mini_hall_bookings ON mini_halls.hall_number = mini_hall_bookings.hall_number " +
                                "WHERE mini_hall_bookings.name = ?";
            PreparedStatement hallStmt = conn.prepareStatement(hallQuery);
            hallStmt.setString(1, customerName);
            ResultSet hallRs = hallStmt.executeQuery();

            if (hallRs.next()) {
                int hallNumber = hallRs.getInt("hall_number");
                double pricePerHour = hallRs.getDouble("price_per_hour");
                pricePerHourField.setText(String.valueOf(pricePerHour));

                // Fetch the time slot for this booking
                String bookingQuery = "SELECT time_slot FROM mini_hall_bookings WHERE name = ?";
                PreparedStatement bookingStmt = conn.prepareStatement(bookingQuery);
                bookingStmt.setString(1, customerName);
                ResultSet bookingRs = bookingStmt.executeQuery();

                if (bookingRs.next()) {
                    String timeSlot = bookingRs.getString("time_slot");
                    calculateDuration(timeSlot);
                }
            } else {
                JOptionPane.showMessageDialog(this, "No booking found for this customer.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculateDuration(String timeSlot) {
        // Parse the time slot string to extract start and end times
        String[] times = timeSlot.split(" - ");
        if (times.length == 2) {
            String startTime = times[0].trim();
            String endTime = times[1].trim();

            try {
                LocalTime start = LocalTime.parse(startTime, java.time.format.DateTimeFormatter.ofPattern("h:mm a"));
                LocalTime end = LocalTime.parse(endTime, java.time.format.DateTimeFormatter.ofPattern("h:mm a"));
                Duration duration = Duration.between(start, end);

                // Set the duration in hours
                long hours = duration.toHours();
                durationField.setText(String.valueOf(hours));

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error parsing time slot: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid time slot format.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculateBill() {
        String customerName = customerNameField.getText().trim();
        String extensionInput = extensionField.getText().trim();
        String durationInput = durationField.getText().trim();

        int durationHours;
        try {
            durationHours = Integer.parseInt(durationInput);
            if (durationHours <= 0) throw new NumberFormatException();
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

        // Calculate the extra service charges
        String selectedService = (String) serviceComboBox.getSelectedItem();
        double serviceCharge = 0.0;
        if ("Catering".equals(selectedService)) {
            serviceCharge = 1500.0;  // Example charge for catering
        } else if ("Decoration".equals(selectedService)) {
            serviceCharge = 1000.0;  // Example charge for decoration
        } else if ("Sound System".equals(selectedService)) {
            serviceCharge = 800.0;   // Example charge for sound system
        } else if ("Projector".equals(selectedService)) {
            serviceCharge = 1200.0;  // Example charge for projector
        }

        double pricePerHour;
        try {
            pricePerHour = Double.parseDouble(pricePerHourField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid price per hour.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double totalCost = pricePerHour * durationHours;

        // Add extension cost
        double extensionCost = extensionHours * pricePerHour;

        // Calculate total bill
        double totalBill = totalCost + serviceCharge + extensionCost;
        double taxAmount = totalBill * TAX_RATE;
        double finalBill = totalBill + taxAmount;

        // Display bill details in a formatted way
        String billDetails = String.format(
            "---------------------------------------------------------\n" +
            "                     %s\n" +
            "              Address: %s\n" +
            "             Contact: %s\n" +
            "              Email: %s\n" +
            "---------------------------------------------------------\n\n" +
            "Customer Name        : %s\n" +
            "Duration             : %d hours\n" +
            "Extension            : %d hours\n" +
            "Service              : %s\n" +
            "Price per Hour       : ₹%.2f\n" +
            "Total Cost           : ₹%.2f\n" +
            "Extension Cost       : ₹%.2f\n" +
            "Tax (2%%)            : ₹%.2f\n" +
            "---------------------------------------------------------\n" +
            "Total Bill           : ₹%.2f\n" +
            "---------------------------------------------------------\n",
            HOTEL_NAME, HOTEL_ADDRESS, HOTEL_CONTACT, HOTEL_EMAIL,
            customerName, durationHours, extensionHours, selectedService,
            pricePerHour, totalCost, extensionCost, taxAmount, finalBill
        );

        JOptionPane.showMessageDialog(this, billDetails, "Bill Details", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MiniHallBookingBillGUI gui = new MiniHallBookingBillGUI();
                gui.setVisible(true);
            }
        });
    }
}
