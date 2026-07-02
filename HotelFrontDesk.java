package miniproject1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class HotelFrontDesk extends JFrame {
    // Constructor to set up the GUI
    class CheckInDialog extends JDialog {
        private JTextField guestNameField;
        private JTextField roomNumberField;
        private JButton checkInButton;

        public CheckInDialog(Frame parent) {
            super(parent, "Guest Check-In", true);
            setLayout(new GridLayout(3, 2));
            setSize(300, 150);

            // Guest Name
            add(new JLabel("Guest Name:"));
            guestNameField = new JTextField();
            add(guestNameField);

            // Room Number
            add(new JLabel("Room Number:"));
            roomNumberField = new JTextField();
            add(roomNumberField);

            // Check-In Button
            checkInButton = new JButton("Check In");
            add(checkInButton);

            checkInButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String guestName = guestNameField.getText();
                    String roomNumber = roomNumberField.getText();
                    JOptionPane.showMessageDialog(CheckInDialog.this, "Guest " + guestName + " checked in to room " + roomNumber);
                    dispose(); // Close the dialog after check-in
                }
            });
        }
    }

    public HotelFrontDesk() {
        setTitle("Hotel Front Desk Management System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Layout Manager
        setLayout(new BorderLayout());

        // Panel for buttons and sections
        JPanel menuPanel = new JPanel(new GridLayout(1, 5));
        menuPanel.setBorder(BorderFactory.createTitledBorder("Main Menu"));

        // Buttons for various actions
        JButton guestManagementButton = new JButton("Guest Management");
        JButton reservationManagementButton = new JButton("Reservation Management");
        JButton checkInOutButton = new JButton("Check-In/Out");
        JButton promotionsButton = new JButton("Promotions");
        JButton reportsButton = new JButton("Reports");

        // Add buttons to the panel
        menuPanel.add(guestManagementButton);
        menuPanel.add(reservationManagementButton);
        menuPanel.add(checkInOutButton);
        menuPanel.add(promotionsButton);
        menuPanel.add(reportsButton);

        // Panel for current occupancy and notifications
        JPanel statusPanel = new JPanel(new BorderLayout());
        JLabel occupancyLabel = new JLabel("Current Occupancy: 25/100", JLabel.CENTER);
        statusPanel.add(occupancyLabel, BorderLayout.CENTER);

        JTextArea notificationsTextArea = new JTextArea(4, 20);
        notificationsTextArea.setText("Notifications:\n- 3 guests checking out today\n- VIP guest arriving at 3 PM");
        notificationsTextArea.setEditable(false);
        notificationsTextArea.setBackground(Color.LIGHT_GRAY);
        statusPanel.add(new JScrollPane(notificationsTextArea), BorderLayout.SOUTH);

        // Bottom Panel with Check-In/Out and New Reservation buttons
        JPanel actionPanel = new JPanel(new GridLayout(1, 3));
        JButton checkInButton = new JButton("Check In");
        JButton checkOutButton = new JButton("Check Out");
        JButton newReservationButton = new JButton("New Reservation");

        actionPanel.add(checkInButton);
        actionPanel.add(checkOutButton);
        actionPanel.add(newReservationButton);

        // Add the panels to the frame
        add(menuPanel, BorderLayout.NORTH);
        add(statusPanel, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        // Action Listener for Check In button
        checkInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open CheckInDialog when "Check In" button is clicked
                CheckInDialog dialog = new CheckInDialog(HotelFrontDesk.this);
                dialog.setLocationRelativeTo(HotelFrontDesk.this); // Center the dialog
                dialog.setVisible(true);
            }
        });

        // Show the frame
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new HotelFrontDesk();
            }
        });
    }
}
