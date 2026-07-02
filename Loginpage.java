package miniproject2;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.awt.Font;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.awt.event.ActionEvent;

public class Loginpage extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField adminNameField;
    private JPasswordField adminPasswordField;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    Loginpage frame = new Loginpage();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    public Loginpage() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(0, 0, 1450, 957);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblNewLabel = new JLabel("ADMIN LOGIN");
        lblNewLabel.setFont(new Font("Segoe Script", Font.BOLD, 49));
        lblNewLabel.setBounds(546, 80, 483, 103);
        contentPane.add(lblNewLabel);

        adminNameField = new JTextField();
        adminNameField.setFont(new Font("Tahoma", Font.PLAIN, 22));
        adminNameField.setBounds(629, 288, 426, 38);
        contentPane.add(adminNameField);
        adminNameField.setColumns(10);

        JLabel lblNewLabel_1 = new JLabel("Admin Name:");
        lblNewLabel_1.setFont(new Font("Tahoma", Font.PLAIN, 31));
        lblNewLabel_1.setBounds(324, 288, 321, 54);
        contentPane.add(lblNewLabel_1);

        JLabel lblNewLabel_2 = new JLabel("Password:");
        lblNewLabel_2.setFont(new Font("Tahoma", Font.PLAIN, 31));
        lblNewLabel_2.setBounds(324, 412, 293, 54);
        contentPane.add(lblNewLabel_2);

        adminPasswordField = new JPasswordField();
        adminPasswordField.setFont(new Font("Tahoma", Font.PLAIN, 21));
        adminPasswordField.setBounds(629, 419, 426, 38);
        contentPane.add(adminPasswordField);

        JButton nextbtn = new JButton("LOGIN");
        nextbtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Database credentials for hotel management system
                final String DB_URL = "jdbc:mysql://localhost:3306/hotel_management"; // Update with your actual DB name
                final String USER = "root";
                final String PASS = "admin123";

                Connection connection = null;

                try {
                    // Establish the connection
                    connection = DriverManager.getConnection(DB_URL, USER, PASS);
                   // System.out.println("Connected to the database successfully!");
                    Statement st;
                    st = connection.createStatement();
                    ResultSet rs1, rs2;
                    String adminName = adminNameField.getText();
                    String adminPass = new String(adminPasswordField.getPassword());

                    // Check if the admin exists in the hotel database
                    String sql1 = "SELECT COUNT(*) FROM admin WHERE name='" + adminName + "'";
                    rs1 = st.executeQuery(sql1);
                    rs1.next();
                    int adminExists = rs1.getInt(1);

                    if (adminExists == 1) {
                        // Validate password
                        String sql2 = "SELECT COUNT(*) FROM admin WHERE name='" + adminName + "' AND password='" + adminPass + "'";
                        rs2 = st.executeQuery(sql2);
                        rs2.next();
                        int validLogin = rs2.getInt(1);

                        if (validLogin == 1) {
                            // Move to the next page (admin dashboard or home page)
                            Adminfrontpage dashboard = new Adminfrontpage();
                            dashboard.setVisible(true);
                            setVisible(false);
                        } else {
                            JOptionPane.showMessageDialog(null, "Incorrect password!");
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Admin not registered!");
                    }
                } catch (SQLException e1) {
                    System.err.println("Connection failed: " + e1.getMessage());
                }
            }
        });
        nextbtn.setFont(new Font("Trebuchet MS", Font.BOLD, 22));
        nextbtn.setBounds(1084, 548, 156, 45);
        contentPane.add(nextbtn);
        

        JButton btnNewButton_1 = new JButton("");
      //  btnNewButton_1.setBackground(SystemColor.controlHighlight);
        btnNewButton_1.setIcon(new ImageIcon("C:\\Users\\Rajesh\\Downloads\\Screenshot 2024-10-24 at 21-06-08 Hide Generic black fill icon Freepik.png"));
        btnNewButton_1.setBounds(1057, 419, 59, 45);
        contentPane.add(btnNewButton_1);

        JButton btnNewButton_2 = new JButton("");
        btnNewButton_2.setIcon(new ImageIcon("C:\\Users\\Rajesh\\Downloads\\Screenshot 2024-10-24 at 21-09-48 Eye Generic black fill icon Freepik.png"));
        btnNewButton_2.setBounds(1057, 419, 59, 47);
        btnNewButton_2.setVisible(false);
        contentPane.add(btnNewButton_2);

        // Toggle password visibility
        btnNewButton_1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                adminPasswordField.setEchoChar((char) 0);
                btnNewButton_1.setVisible(false);
                btnNewButton_2.setVisible(true);
            }
        });

        btnNewButton_2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                adminPasswordField.setEchoChar('*');
                btnNewButton_2.setVisible(false);
                btnNewButton_1.setVisible(true);
            }
        });
    }
}
