package miniproject2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.Month;
import java.util.LinkedHashMap;

public class reportchart extends JPanel {
    private int[] revenues = new int[4]; // Revenue for Single, Double, Suite, Mini Hall    
    private int[] bookings = new int[4]; // {Single, Double, Suite, Mini Hall}
    private final String[] roomTypes = {"Single", "Double",  "Mini Hall","Suite"};
    private final Color[] colors = {Color.BLUE, Color.GREEN, Color.ORANGE, Color.MAGENTA};
    private JComboBox<String> monthSelector;
    private static final LinkedHashMap<String, Integer> monthMap = new LinkedHashMap<>();
    private JTable revenueTable;

    public reportchart() {
        setLayout(null);
        setupMonthMap();
        setupMonthSelector();
        setupRevenueTable();
        fetchDataFromDatabase(LocalDate.now().getMonthValue()); // Default to current month
    }

    private void setupMonthMap() {
        for (Month m : Month.values()) {
            monthMap.put(m.name().substring(0, 1).toUpperCase() + m.name().substring(1).toLowerCase(), m.getValue());
        }
    }

    private void setupMonthSelector() {
        monthSelector = new JComboBox<>(monthMap.keySet().toArray(new String[0]));
        monthSelector.setBounds(10, 5, 150, 25);
        add(monthSelector);

        monthSelector.addActionListener(e -> {
            int selectedMonth = monthMap.get((String) monthSelector.getSelectedItem());
            fetchDataFromDatabase(selectedMonth);
            updateRevenueTable();
            repaint();
        });
    }

    private void fetchDataFromDatabase(int month) {
        bookings = new int[4];
        revenues = new int[4];

        String url = "jdbc:mysql://localhost:3306/hotel_management";
        String user = "root";
        String password = "admin123";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // Room bookings and revenue
            String roomQuery = "SELECT room_type, COUNT(*) AS total, SUM(TIMESTAMPDIFF(DAY, b.check_in_date, b.check_out_date) * r.price) AS revenue " +
                    "FROM bookings b " +
                    "JOIN rooms r ON b.room_id = r.room_id " +
                    "WHERE MONTH(b.check_in_date) = ? " +
                    "GROUP BY r.room_type";

            try (PreparedStatement stmt = conn.prepareStatement(roomQuery)) {
                stmt.setInt(1, month);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String roomType = rs.getString("room_type");
                        int count = rs.getInt("total");
                        int revenue = rs.getInt("revenue");

                        for (int i = 0; i < 3; i++) {
                            if (roomTypes[i].equalsIgnoreCase(roomType)) {
                                bookings[i] = count;
                                revenues[i] = revenue;
                                break;
                            }
                        }
                    }
                }
            }

            // Mini Hall revenue: ₹1300 per booking
            String hallQuery = "SELECT COUNT(*) AS total FROM mini_hall_bookings WHERE MONTH(program_date) = ?";

            try (PreparedStatement stmt2 = conn.prepareStatement(hallQuery)) {
                stmt2.setInt(1, month);
                try (ResultSet rs2 = stmt2.executeQuery()) {
                    if (rs2.next()) {
                        int hallCount = rs2.getInt("total");
                        bookings[2] = hallCount;
                        revenues[2] = hallCount * 1300;
                        System.out.println("Mini Hall Bookings for Month " + month + ": " + hallCount);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawBarChart(g);
        drawPieChart(g);
        setupRevenueTable();

    }

    private void drawBarChart(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int chartWidth = getWidth() / 2;
        int chartHeight = getHeight() - 200;
        int padding = 60;
        int maxBookings = 50;
        int barWidth = (chartWidth - 2 * padding) / bookings.length;

        for (int i = 0; i < bookings.length; i++) {
            int barHeight = (int)((double) bookings[i] / maxBookings * (chartHeight - 2 * padding));
            int x = padding + i * barWidth;
            int y = chartHeight - padding - barHeight;

            g2.setColor(colors[i]);
            g2.fillRect(x, y, barWidth - 20, barHeight);

            g2.setColor(Color.BLACK);
            g2.drawString(bookings[i] + " bookings", x + 5, y - 5);
            g2.drawString(roomTypes[i], x + 5, chartHeight - padding + 15);
        }

        g2.drawLine(padding, chartHeight - padding, chartWidth - padding + 60, chartHeight - padding);
        g2.drawLine(padding, padding, padding, chartHeight - padding);
        g2.drawString("Room + Hall Bookings (Bar Chart)", chartWidth / 2 - 60, 40);
    }

    private void drawPieChart(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int pieX = getWidth() / 2 + 50;
        int pieY = 80;
        int pieWidth = 200;
        int pieHeight = 200;

        int total = 0;
        for (int count : bookings) total += count;
        if (total == 0) total = 1;

        int startAngle = 0;
        for (int i = 0; i < bookings.length; i++) {
            int angle = (int)Math.round((double) bookings[i] / total * 360);
            g2.setColor(colors[i]);
            g2.fillArc(pieX, pieY, pieWidth, pieHeight, startAngle, angle);
            startAngle += angle;
        }

        int legendX = pieX;
        int legendY = pieY + pieHeight + 30;
        for (int i = 0; i < roomTypes.length; i++) {
            g2.setColor(colors[i]);
            g2.fillRect(legendX, legendY + i * 20, 10, 10);
            g2.setColor(Color.BLACK);
            g2.drawString(roomTypes[i], legendX + 15, legendY + i * 20 + 10);
        }

        g2.drawString("Room + Hall Booking Share (Pie Chart)", pieX + 20, pieY - 10);
    }

    private void setupRevenueTable() {
        String[] columns = {"Room Type", "Revenue (₹)"};
        Object[][] data = new Object[4][2];

        for (int i = 0; i < 4; i++) {
            data[i][0] = roomTypes[i];
            data[i][1] = "₹" + revenues[i];
        }

        revenueTable = new JTable(data, columns);
        revenueTable.setEnabled(false);
        revenueTable.setRowHeight(30);

        JScrollPane scrollPane = new JScrollPane(revenueTable);
        scrollPane.setBounds(50, getHeight() - 150, 700, 100);
        add(scrollPane);
    }

    private void updateRevenueTable() {
        for (int i = 0; i < 4; i++) {
            revenueTable.setValueAt("₹" + revenues[i], i, 1);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Hotel Management - Monthly Booking Charts");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(800, 500);
        frame.setLayout(null);

        reportchart chartPanel = new reportchart();
        chartPanel.setBounds(0, 0, 1600, 700);
        frame.add(chartPanel);

        frame.setVisible(true);
    }
}
