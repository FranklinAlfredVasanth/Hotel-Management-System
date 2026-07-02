package miniproject2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Adminfrontpage extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Adminfrontpage frame = new Adminfrontpage();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Adminfrontpage() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(0, 0, 1500, 800);  // Adjust window size
        contentPane = new JPanel();
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // Title Label
        JLabel lblAdminTitle = new JLabel("Hotel Admin Dashboard");
        lblAdminTitle.setFont(new Font("Tahoma", Font.BOLD, 30));
        lblAdminTitle.setBounds(480, 50, 400, 50);
        contentPane.add(lblAdminTitle);

        // Button to Update Hotel Details
        JButton btnViewBookings = new JButton("UPDATE hotel details");
        btnViewBookings.setFont(new Font("Tahoma", Font.PLAIN, 16));
        btnViewBookings.setBounds(530, 150, 200, 50);
        btnViewBookings.addActionListener(e -> {
            AdminPage frame = new AdminPage();
            frame.setVisible(true);
        });
        contentPane.add(btnViewBookings);

        // Button for Front Desk
        JButton btnAddBooking = new JButton("Front desk");
        btnAddBooking.setFont(new Font("Tahoma", Font.PLAIN, 16));
        btnAddBooking.setBounds(530, 250, 200, 50);
        btnAddBooking.addActionListener(e -> {
            calcander frame = new calcander();
            frame.createAndShowGUI(); // Assuming this method exists
        });
        contentPane.add(btnAddBooking);

        // Button to Generate Report
        JButton btnCheckAvailability = new JButton("Generate Report");
        btnCheckAvailability.setFont(new Font("Tahoma", Font.PLAIN, 16));
        btnCheckAvailability.setBounds(530, 350, 200, 50);
        btnCheckAvailability.addActionListener(e -> {
            JFrame reportFrame = new JFrame("Monthly Booking Report");
            reportFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            reportFrame.setSize(800, 500);
            reportFrame.setLayout(null);

            reportchart chartPanel = new reportchart();
            chartPanel.setBounds(0, 0, 800, 500);
            reportFrame.add(chartPanel);

            reportFrame.setLocationRelativeTo(null); // Center the window
            reportFrame.setVisible(true);
        });

        contentPane.add(btnCheckAvailability);
        

        // Button to Update Hotel Details
        JButton btnupdateinven = new JButton("UPDATE Inventory");
        btnupdateinven.setFont(new Font("Tahoma", Font.PLAIN, 16));
        btnupdateinven.setBounds(530, 450, 200, 50);
        btnupdateinven.addActionListener(e -> {
            LaundryAdminPage frame = new LaundryAdminPage();
            frame.setVisible(true);
        });
        contentPane.add( btnupdateinven);
    }
}
