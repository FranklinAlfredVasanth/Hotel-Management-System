package miniproject2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.sql.Date;
import java.util.*;
import javax.swing.Timer;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;


public class calcander {

    private JFrame frame;
    private JPanel calendarPanel;
    private JLabel selectedDateLabel,roomLabel,miniLabel;
    private Calendar calendar;
    private int currentYear, currentMonth;
    private String selectedDate = "";

    // Clock-related variables
    private DigitalClock clock;

    // Hotel Management System variables
    private JPanel roomPanel, housekeepingPanel;
    private JTable roomTable, miniHallTable;
    private DefaultTableModel roomTableModel, miniHallTableModel;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "admin123";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new calcander().createAndShowGUI());
    }

    // Constructor to initialize both Calendar and Clock
    public calcander() {
        clock = new DigitalClock();  // Initialize the clock once
        calendar = Calendar.getInstance();
        currentYear = calendar.get(Calendar.YEAR);
        currentMonth = calendar.get(Calendar.MONTH);
        frame = new JFrame("Calendar and Hotel Management System");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.setSize(1500, 800);
        frame.setLayout(null);
    }

    // Static DigitalClock class
    public static class DigitalClock extends JPanel {
        private Timer timer;
        private JLabel timeLabel;

        public DigitalClock() {
            timeLabel = new JLabel("", SwingConstants.CENTER);
            timeLabel.setFont(new Font("Arial", Font.PLAIN, 50));
            timeLabel.setForeground(Color.BLACK);
            setLayout(new BorderLayout());
            add(timeLabel, BorderLayout.CENTER);

            timer = new Timer(1000, e -> updateClock());
            timer.start();
        }

        private void updateClock() {
            Calendar calendar = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
            String currentTime = sdf.format(calendar.getTime());
            timeLabel.setText(currentTime);
        }
    }

    public void createAndShowGUI() {
        // Setup Calendar at the bottom-right corner
        calendarPanel = new JPanel();
        calendarPanel.setLayout(new GridLayout(0, 7));  // 7 columns for days of the week
        calendarPanel.setBounds(1000, 350, 350, 250);
        frame.add(calendarPanel);

        selectedDateLabel = new JLabel("Selected Date: ", SwingConstants.LEFT);
        selectedDateLabel.setBounds(1000, 670, 200, 30);
        frame.add(selectedDateLabel);

        clock.setBounds(1050, 5, 200, 200);
        frame.add(clock);

        roomPanel = new JPanel();
        roomPanel.setLayout(new BorderLayout());

        roomLabel = new JLabel("ROOM DETAIL'S", SwingConstants.LEFT);
        roomLabel.setBounds(250, 150, 400, 300);
        frame.add(roomLabel);
        
        // Set up Room Table for displaying room data
        roomTableModel = new DefaultTableModel(new String[]{"Room Number", "Room Type", "Capacity", "Features", "AC/Non-AC", "Price"}, 0);
        roomTable = new JTable(roomTableModel);
        roomTable.setDefaultRenderer(Object.class, new RoomStatusRenderer());
        JScrollPane roomScrollPane = new JScrollPane(roomTable);
        roomScrollPane.setBounds(250, 350, 600, 300);
        frame.add(roomScrollPane);

        miniLabel = new JLabel("MINI HALL TIME SLOT's ", SwingConstants.LEFT);
        miniLabel.setBounds(250, -10, 400, 105);
        frame.add(miniLabel);
        
        // Set up Mini Hall Table for displaying mini hall availability
        miniHallTableModel = new DefaultTableModel(new String[]{"Time Slot"}, 0);
        miniHallTable = new JTable(miniHallTableModel);
        JScrollPane miniHallScrollPane = new JScrollPane(miniHallTable);
        miniHallScrollPane.setBounds(250, 50, 600, 105);
        frame.add(miniHallScrollPane);

        // Calendar setup
        setupCalendar();

        // Buttons for Room Booking, Hall Booking, Housekeeping
        setupButtons();

        // Housekeeping Panel Setup (Left side of the screen)
        setupHousekeepingPanel();
        
        Date today = new Date(System.currentTimeMillis());
        selectedDateLabel.setText("Selected Date: " + new SimpleDateFormat("dd/MM/yyyy").format(today));
        fetchRoomData(today);
        fetchMiniHallData(today);
        
        frame.setVisible(true);
    }

    // Set up the calendar display
    private void setupCalendar() {
        updateCalendar();
    }

    private void updateCalendar() {
        calendar.set(currentYear, currentMonth, 1);
        int firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        calendarPanel.removeAll();

        // Navigation panel for month/year selection and buttons
        JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER)); // Centered layout
        
        // Month name label
        JLabel monthNameLabel = new JLabel(calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault()), SwingConstants.CENTER);
        monthNameLabel.setFont(new Font("Arial", Font.BOLD, 16)); // Set font style and size
      //  frame.add(monthNameLabel); // Add month name to the navigation panel
        monthNameLabel.setBounds(450, 50, 1400, 505);
        
        // Navigation buttons
        JButton previousButton = new JButton("< Previous");
        JButton nextButton = new JButton("Next >");
        
        previousButton.addActionListener(e -> {
            if (currentMonth == 0) {
                currentMonth = 11; // December
                currentYear--;
            } else {
                currentMonth--;
            }
            updateCalendar();
        });

        nextButton.addActionListener(e -> {
            if (currentMonth == 11) {
                currentMonth = 0; // January
                currentYear++;
            } else {
                currentMonth++;
            }
            updateCalendar();
        });

        // Month selection
        String[] monthNames = {"January", "February", "March", "April", "May", "June", 
                               "July", "August", "September", "October", "November", "December"};
        JComboBox<String> monthComboBox = new JComboBox<>(monthNames);
        monthComboBox.setSelectedIndex(currentMonth);
        monthComboBox.addActionListener(e -> {
            currentMonth = monthComboBox.getSelectedIndex();
            updateCalendar();
        });

        // Year selection
        JComboBox<Integer> yearComboBox = new JComboBox<>();
        for (int year = 1900; year <= 2100; year++) {
            yearComboBox.addItem(year);
        }
        yearComboBox.setSelectedItem(currentYear);
        yearComboBox.addActionListener(e -> {
            currentYear = (Integer) yearComboBox.getSelectedItem();
            updateCalendar();
        });

        // Add components to the navigation panel
        frame.add(previousButton);
        previousButton.setBounds(1000, 300, 60, 35);
        frame.add(monthComboBox);
        monthComboBox.setBounds(1070, 300, 60, 35);
        frame.add(yearComboBox);
        yearComboBox.setBounds(1140, 300, 60, 35);
        frame.add(nextButton);
        nextButton.setBounds(1210, 300, 60, 35);
        
        // Add navigation panel to the calendar panel
        calendarPanel.add(navigationPanel);

        // Day labels for the week (Sun, Mon, Tue, etc.)
        String[] dayLabels = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String label : dayLabels) {
            calendarPanel.add(new JLabel(label, SwingConstants.CENTER));
        }

        // Empty labels before the first day of the month
        for (int i = 1; i < firstDayOfWeek; i++) {
            calendarPanel.add(new JLabel(""));
        }

        // Add days of the month to the calendar
        for (int day = 1; day <= daysInMonth; day++) {
            final int currentDay = day;
            JLabel dayLabel = new JLabel(String.valueOf(day), SwingConstants.CENTER);
            dayLabel.setOpaque(true);
            dayLabel.setBackground(new Color(135, 206, 235));
            dayLabel.setForeground(Color.WHITE);

            // Mouse listener to select a date
            dayLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectedDateLabel.setText("Selected Date: " + currentDay + "/" + (currentMonth + 1) + "/" + currentYear);

                    Calendar selectedDateCalendar = Calendar.getInstance();
                    selectedDateCalendar.set(currentYear, currentMonth, currentDay);
                    Date selectedDate = new Date(selectedDateCalendar.getTimeInMillis());

                    // Pass the selected date to both fetchRoomData and fetchMiniHallData
                    fetchRoomData(selectedDate);
                    fetchMiniHallData(selectedDate);
                }
            });

            calendarPanel.add(dayLabel);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }
    
    // Buttons for Room Booking, Hall Booking, and Housekeeping
    private void setupButtons() {
        JButton bookRoomButton = new JButton("Book Room");
        bookRoomButton.setBounds(250, 660, 150, 40);
        bookRoomButton.addActionListener(e -> bookRoom());
        frame.add(bookRoomButton);

        JButton bookHallButton = new JButton("Book Hall");
        bookHallButton.setBounds(450, 660, 150, 40);
        bookHallButton.addActionListener(e -> bookHall());
        frame.add(bookHallButton);
        
        JButton checkout = new JButton("Check Out");
        checkout.setBounds(650, 660, 150, 40);
        checkout.addActionListener(e -> bill());
        frame.add(checkout);
        
        JButton minihallb = new JButton("Mini Hall Bill");
        minihallb.setBounds(850, 660, 150, 40);
        minihallb.addActionListener(e -> minbill());
        frame.add(minihallb);

        JButton laundryBtn = new JButton("Laundry");
        laundryBtn.setBounds(0, 150, 150, 40);
        laundryBtn.addActionListener(e -> showLaundryWindow());
        frame.add(laundryBtn);

        JButton admin = new JButton("admin login");
        admin.setBounds(0, 0, 150, 40);
        admin.addActionListener(e -> adminpage());
        frame.add(admin);
        
        JButton asstoroom = new JButton("Assign things to room");
        asstoroom.setBounds(0, 50, 150, 40);
        asstoroom.addActionListener(e -> inventorypage());
        frame.add(asstoroom);
        
        JButton slideFrameBtn = new JButton("Room images");
        slideFrameBtn.setBounds(0, 100, 150, 40);
        slideFrameBtn.addActionListener(e -> openSlidingFrame());
        frame.add(slideFrameBtn);

    }

    private void showLaundryWindow() {
        JFrame laundryFrame = new JFrame("Laundry Items");
        laundryFrame.setSize(500, 400);
        laundryFrame.setLayout(new BorderLayout());

        DefaultTableModel laundryModel = new DefaultTableModel(new String[]{"Item Name", "Quantity"}, 0);
        JTable laundryTable = new JTable(laundryModel);
        JScrollPane scrollPane = new JScrollPane(laundryTable);
        laundryFrame.add(scrollPane, BorderLayout.CENTER);

        // Load laundry items
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT item_name, quantity FROM laundry")) {

            while (rs.next()) {
                String itemName = rs.getString("item_name");
                int quantity = rs.getInt("quantity");
                laundryModel.addRow(new Object[]{itemName, quantity});
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error loading laundry data: " + e.getMessage());
        }

        // Move button at the bottom
        JButton moveButton = new JButton("Move to Housekeeping");
        moveButton.addActionListener(e -> {
            int selectedRow = laundryTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(laundryFrame, "Please select an item to move.");
                return;
            }

            String itemName = (String) laundryModel.getValueAt(selectedRow, 0);
            int maxQty = (int) laundryModel.getValueAt(selectedRow, 1);

            String input = JOptionPane.showInputDialog(laundryFrame, "Enter quantity to move (max " + maxQty + "):");
            if (input == null) return;

            try {
                int qtyToMove = Integer.parseInt(input);
                if (qtyToMove <= 0 || qtyToMove > maxQty) {
                    JOptionPane.showMessageDialog(laundryFrame, "Invalid quantity.");
                    return;
                }
                returnItemToHousekeepingPartial(itemName, qtyToMove);
                laundryFrame.dispose();
                showLaundryWindow(); // Refresh window
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(laundryFrame, "Please enter a valid number.");
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(moveButton);
        laundryFrame.add(bottomPanel, BorderLayout.SOUTH);

        laundryFrame.setVisible(true);
    }

    private void returnItemToHousekeepingPartial(String itemName, int qtyToMove) {
        String selectQuery = "SELECT quantity FROM housekeeping_inventory WHERE item_name = ?";
        String updateQuery = "UPDATE housekeeping_inventory SET quantity = quantity + ? WHERE item_name = ?";
        String insertQuery = "INSERT INTO housekeeping_inventory (item_name, quantity, status) VALUES (?, ?, 'available')";
        String updateLaundryQuery = "UPDATE laundry SET quantity = quantity - ? WHERE item_name = ?";
        String deleteLaundryQuery = "DELETE FROM laundry WHERE item_name = ? AND quantity = 0";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            conn.setAutoCommit(false);

            // Update housekeeping table
            try (PreparedStatement selectStmt = conn.prepareStatement(selectQuery)) {
                selectStmt.setString(1, itemName);
                ResultSet rs = selectStmt.executeQuery();

                if (rs.next()) {
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                        updateStmt.setInt(1, qtyToMove);
                        updateStmt.setString(2, itemName);
                        updateStmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                        insertStmt.setString(1, itemName);
                        insertStmt.setInt(2, qtyToMove);
                        insertStmt.executeUpdate();
                    }
                }
            }

            // Update or delete from laundry table
            try (PreparedStatement updateLaundryStmt = conn.prepareStatement(updateLaundryQuery)) {
                updateLaundryStmt.setInt(1, qtyToMove);
                updateLaundryStmt.setString(2, itemName);
                updateLaundryStmt.executeUpdate();
            }

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteLaundryQuery)) {
                deleteStmt.setString(1, itemName);
                deleteStmt.executeUpdate(); // Will only delete if quantity is 0
            }

            conn.commit();
            JOptionPane.showMessageDialog(frame, "Moved " + qtyToMove + " of " + itemName + " to housekeeping.");

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error transferring item: " + e.getMessage());
        }
    }

    // Housekeeping Panel
    private void setupHousekeepingPanel() {
        housekeepingPanel = new JPanel();
        housekeepingPanel.setBounds(0, 250, 200, 700);
        housekeepingPanel.setBackground(Color.LIGHT_GRAY);
        housekeepingPanel.setLayout(new BoxLayout(housekeepingPanel, BoxLayout.Y_AXIS));

        JLabel housekeepingLabel = new JLabel("Housekeeping", SwingConstants.CENTER);
        housekeepingLabel.setFont(new Font("Arial", Font.BOLD, 20));
        housekeepingLabel.setForeground(Color.BLACK);
        housekeepingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        housekeepingPanel.add(housekeepingLabel);

        fetchHousekeepingRooms();  // Dynamically fetch and display room checkboxes

        frame.add(housekeepingPanel);
    }

    private void fetchHousekeepingRooms() {
        housekeepingPanel.removeAll();

        JLabel housekeepingLabel = new JLabel("Housekeeping", SwingConstants.CENTER);
        housekeepingLabel.setFont(new Font("Arial", Font.BOLD, 20));
        housekeepingLabel.setForeground(Color.BLACK);
        housekeepingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        housekeepingPanel.add(housekeepingLabel);

        JPanel checkboxPanel = new JPanel(new GridLayout(0, 1, 5, 5));  // 1 column, unlimited rows with spacing

        String query = "SELECT room_number FROM housekeeping";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String roomNumber = rs.getString("room_number");

                JCheckBox roomCheckBox = new JCheckBox("Room " + roomNumber);
                roomCheckBox.setFont(new Font("Arial", Font.PLAIN, 14));
                roomCheckBox.setBackground(Color.WHITE);

                roomCheckBox.addItemListener(e -> {
                    if (e.getStateChange() == ItemEvent.SELECTED) {
                        int confirm = JOptionPane.showConfirmDialog(frame, "Mark Room " + roomNumber + " as cleaned?", "Confirm", JOptionPane.YES_NO_OPTION);
                        if (confirm == JOptionPane.YES_OPTION) {
                            deleteHousekeepingRoom(roomNumber);
                            fetchHousekeepingRooms();  // Refresh the list
                        } else {
                            roomCheckBox.setSelected(false);  // Deselect if canceled
                        }
                    }
                });

                checkboxPanel.add(roomCheckBox);
            }

            JScrollPane scrollPane = new JScrollPane(checkboxPanel);
            scrollPane.setPreferredSize(new Dimension(180, 600)); // Fit within housekeepingPanel
            housekeepingPanel.add(scrollPane);

            housekeepingPanel.revalidate();
            housekeepingPanel.repaint();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error fetching housekeeping data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void deleteHousekeepingRoom(String roomNumber) {
        String deleteQuery = "DELETE FROM housekeeping WHERE room_number = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(deleteQuery)) {
            
            stmt.setString(1, roomNumber);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error deleting room from housekeeping: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    // Room Booking Action
    private void bookRoom() {
        AddGuest frame = new AddGuest();
        frame.setVisible(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refreshPage();
            }
        });
    }

    private void minbill() {
        MiniHallBookingBillGUI frame = new MiniHallBookingBillGUI();
        frame.setVisible(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refreshPage();
            }
        });
    }

    private void bill() {
        HotelBillGUI frame = new HotelBillGUI();
        frame.setVisible(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refreshPage();
            }
        });
    }

    private void bookHall() {
        MiniHall frame = new MiniHall();
        frame.setVisible(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refreshPage();
            }
        });
    }

    private void adminpage() {
        Loginpage frame = new Loginpage();
        frame.setVisible(true);
    }

    private void inventorypage() {
        AssignItemToRoom frame = new AssignItemToRoom();
        frame.setVisible(true);
    }

    private static void openSlidingFrame() {
  	  RoomDisplayUI frame = new RoomDisplayUI();
        frame.setVisible(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
              //  refreshPage();
            }
        });    }

    // Fetch room data from the database
 // Fetch room data from the database
    private void fetchRoomData(Date selectedDate) {
        String query = "SELECT r.room_number, r.room_type, r.capacity, r.with_features, r.ac_nonac, r.status, r.price " +
                       "FROM rooms r " +
                       "WHERE r.status = 'available' " +
                       "AND r.room_number NOT IN (" +
                       "  SELECT rb.room_number " +
                       "  FROM bookings rb " +
                       "  WHERE (? BETWEEN rb.check_in_date AND rb.check_out_date))";
        
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(query)) {
            
            // Set the selected date as a parameter in the query
            stmt.setTimestamp(1, new java.sql.Timestamp(selectedDate.getTime()));
            
            ResultSet rs = stmt.executeQuery();
            roomTableModel.setRowCount(0);  // Clear the previous data
            
            // Process result set and populate the room table
            while (rs.next()) {
                int roomNumber = rs.getInt("room_number");
                String roomType = rs.getString("room_type");
                int capacity = rs.getInt("capacity");
                String features = rs.getString("with_features");
                String acNonAc = rs.getString("ac_nonac");
                String status = rs.getString("status");
                double price = rs.getDouble("price");  // Get the price of the room
                
                // Add each row of room data to the table model
                roomTableModel.addRow(new Object[]{roomNumber, roomType, capacity, features, acNonAc, price});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error fetching room data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshPage() {
        Date today = new Date(System.currentTimeMillis());
        selectedDateLabel.setText("Selected Date: " + new SimpleDateFormat("dd/MM/yyyy").format(today));
        fetchRoomData(today);
        fetchMiniHallData(today);
        fetchHousekeepingRooms();
    }


    private void fetchMiniHallData(Date selectedDate) {
        // 1. Generate all hourly slots
        List<String> allSlots = new ArrayList<>();
        Map<String, Integer> timeToIndex = new HashMap<>();

        // Create time slots from "00:00 - 01:00" to "23:00 - 00:00"
        for (int i = 0; i < 24; i++) {
            String start = String.format("%02d:00", i);
            String end = String.format("%02d:00", (i + 1) % 24);  // Wrap around at 24
            String slot = start + " - " + end;
            allSlots.add(slot);
            timeToIndex.put(start, i); // Only the start time matters
        }

        Set<Integer> blockedIndices = new HashSet<>();

        String query = "SELECT time_slot FROM mini_hall_bookings WHERE program_date = ? AND status = 'occupied'";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setDate(1, new java.sql.Date(selectedDate.getTime()));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String timeSlot = rs.getString("time_slot").trim(); // e.g. "13:00 - 17:00"
                String[] parts = timeSlot.split(" - ");

                if (parts.length >= 2) {
                    String bookedStartTime = parts[0]; // Only consider the start time
                    String bookedEndTime = parts[1];   // End time of the booking

                    Integer startIndex = timeToIndex.get(bookedStartTime);
                    Integer endIndex = timeToIndex.get(bookedEndTime);

                    if (startIndex != null && endIndex != null) {
                        // Block the booked time slot and adjacent times
                        for (int i = startIndex; i <= endIndex; i++) {
                            blockedIndices.add(i); // Block the slots between start and end
                        }

                        // Block one hour before the booked start time
                        if (startIndex > 0) {
                            blockedIndices.add(startIndex - 1);  // One hour before
                        }

                        // Block one hour after the booked end time
                        if (endIndex < 23) {
                            blockedIndices.add(endIndex + 1); // One hour after
                        }
                    }
                }
            }

            // 3. Show only non-blocked slots
            miniHallTableModel.setRowCount(0); // Clear the table

            // Loop through all slots and add only non-blocked slots
            for (int i = 0; i < allSlots.size(); i++) {
                // Ensure we are not adding blocked slots to the table
                if (!blockedIndices.contains(i)) {
                    miniHallTableModel.addRow(new Object[]{allSlots.get(i)});
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error fetching mini hall data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }



    // Custom renderer to color the room status (green for available, red for occupied)
    class RoomStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = (String) table.getValueAt(row, 4);
            if ("Occupied".equals(status)) {
                cell.setBackground(Color.RED);  // Red for occupied rooms
            } else {
                cell.setBackground(Color.GREEN);  // Green for available rooms
            }
            return cell;
        }
    }
}
