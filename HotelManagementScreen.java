package miniproject1;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class HotelManagementScreen extends JFrame {
    private JTextField searchTextField;
    private JTable guestTable;
    private DefaultTableModel tableModel;

    // Hotel Management System variables
    private JPanel roomPanel;
    private Map<Integer, Room> rooms;
    
    // Clock and Calendar variables
    private JLabel clockLabel;
    private JPanel calendarPanel;

    public HotelManagementScreen() {
        setTitle("Hotel Management");
        setSize(900, 600);  // Increase size to accommodate all panels
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize hotel rooms data
        rooms = new HashMap<>();
        loadRoomsData();

        // Layout manager
        setLayout(new BorderLayout());

        // Search Bar and Search Button
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchTextField = new JTextField();
        JButton searchButton = new JButton("Search");
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchTextField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // Table for displaying guest details
        String[] columnNames = {"Name", "Room Number", "Check-In", "Check-Out", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0);
        guestTable = new JTable(tableModel);
        guestTable.setDefaultRenderer(Object.class, new RoomStatusRenderer()); // Set custom renderer for status
        JScrollPane tableScrollPane = new JScrollPane(guestTable);

        // Action buttons panel
        JPanel actionPanel = new JPanel();
        JButton addGuestButton = new JButton("Add Guest");
        JButton editGuestButton = new JButton("Edit Guest");
        JButton deleteGuestButton = new JButton("Delete Guest");
        
        // Adding icons to buttons for better UX
        addGuestButton.setIcon(new ImageIcon("icons/add.png"));
        editGuestButton.setIcon(new ImageIcon("icons/edit.png"));
        deleteGuestButton.setIcon(new ImageIcon("icons/delete.png"));
        
        actionPanel.add(addGuestButton);
        actionPanel.add(editGuestButton);
        actionPanel.add(deleteGuestButton);

        // Guest Details Section
        JPanel guestDetailsPanel = new JPanel(new GridLayout(4, 2));
        guestDetailsPanel.setBorder(BorderFactory.createTitledBorder("Guest Details"));
        JLabel nameLabel = new JLabel("Name: ");
        JLabel roomLabel = new JLabel("Room: ");
        JLabel checkInLabel = new JLabel("Check-In (YYYY-MM-DD): ");
        JLabel checkOutLabel = new JLabel("Check-Out (YYYY-MM-DD): ");
        JTextField nameField = new JTextField();
        JTextField roomField = new JTextField();
        JTextField checkInField = new JTextField();
        JTextField checkOutField = new JTextField();

        guestDetailsPanel.add(nameLabel);
        guestDetailsPanel.add(nameField);
        guestDetailsPanel.add(roomLabel);
        guestDetailsPanel.add(roomField);
        guestDetailsPanel.add(checkInLabel);
        guestDetailsPanel.add(checkInField);
        guestDetailsPanel.add(checkOutLabel);
        guestDetailsPanel.add(checkOutField);

        // Calendar Panel
        calendarPanel = new JPanel();
        calendarPanel.setBorder(BorderFactory.createTitledBorder("Calendar"));
        displayCalendar();

        // Clock Panel
        JPanel clockPanel = new JPanel();
        clockLabel = new JLabel();
        clockLabel.setFont(new Font("Arial", Font.BOLD, 20));
        clockPanel.add(clockLabel);
        updateClock();  // Initial call to display clock

        // Add all components to the frame
        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new BorderLayout());
        eastPanel.add(guestDetailsPanel, BorderLayout.NORTH);
        eastPanel.add(actionPanel, BorderLayout.CENTER);
        eastPanel.add(clockPanel, BorderLayout.SOUTH);

        add(searchPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
        add(eastPanel, BorderLayout.EAST);
        add(calendarPanel, BorderLayout.WEST);

        // Action Listeners
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchGuests(searchTextField.getText());
            }
        });

        addGuestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addGuest(nameField, roomField, checkInField, checkOutField);
            }
        });

        editGuestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editGuest(nameField, roomField, checkInField, checkOutField);
            }
        });

        deleteGuestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteGuest();
            }
        });

        // Table row selection listener to fill guest details in the form
        guestTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = guestTable.getSelectedRow();
            if (selectedRow != -1) {
                nameField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                roomField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                checkInField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                checkOutField.setText(tableModel.getValueAt(selectedRow, 3).toString());
            }
        });
    }

    // Method to update the clock every second
    private void updateClock() {
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                clockLabel.setText(sdf.format(new Date()));
            }
        });
        timer.start();
    }

    // Method to display the current month calendar
    private void displayCalendar() {
        Calendar calendar = Calendar.getInstance();
        String month = new SimpleDateFormat("MMMM yyyy").format(calendar.getTime());
        JLabel calendarLabel = new JLabel(month, JLabel.CENTER);
        calendarLabel.setFont(new Font("Arial", Font.BOLD, 18));
        calendarPanel.add(calendarLabel);

        JPanel daysPanel = new JPanel(new GridLayout(7, 7)); // 7x7 grid for the days
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String dayName : dayNames) {
            daysPanel.add(new JLabel(dayName, JLabel.CENTER));
        }

        // Current month calendar display
        calendar.set(Calendar.DAY_OF_MONTH, 1); // Set to the first day of the month
        int firstDayOfMonth = calendar.get(Calendar.DAY_OF_WEEK);
        int lastDayOfMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Empty labels for the days before the first day of the month
        for (int i = 1; i < firstDayOfMonth; i++) {
            daysPanel.add(new JLabel(""));
        }

        // Add the actual day numbers to the calendar
        for (int day = 1; day <= lastDayOfMonth; day++) {
            daysPanel.add(new JLabel(String.valueOf(day), JLabel.CENTER));
        }

        calendarPanel.add(daysPanel);
    }

    // Search for guests by name or ID (in this case, simple filter by name)
    private void searchGuests(String searchTerm) {
        // Clear existing rows
        tableModel.setRowCount(0);

        // Example data, you would replace this with real data from your database or list
        String[][] guestData = {
                {"John Doe", "101", "2025-01-01", "2025-05-01"},
                {"Jane Smith", "102", "2025-02-01", "2025-06-01"},
                {"Alice Johnson", "103", "2025-02-01", "2025-05-01"}
        };

        // Add guests to the table model if the name matches the search term
        for (String[] guest : guestData) {
            if (guest[0].toLowerCase().contains(searchTerm.toLowerCase())) {
                tableModel.addRow(guest);
            }
        }
    }

    // Add a new guest
    private void addGuest(JTextField nameField, JTextField roomField, JTextField checkInField, JTextField checkOutField) {
        String name = nameField.getText();
        String room = roomField.getText();
        String checkIn = checkInField.getText();
        String checkOut = checkOutField.getText();

        // Validate the input
        if (name.isEmpty() || room.isEmpty() || checkIn.isEmpty() || checkOut.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        // Validate the date format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            LocalDate.parse(checkIn, formatter);
            LocalDate.parse(checkOut, formatter);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter valid dates in YYYY-MM-DD format.");
            return;
        }

        // Check if room is available
        Room roomObj = rooms.get(Integer.parseInt(room));
        boolean isAvailable = roomObj.isAvailableOnDate(checkIn);
        String status = isAvailable ? "Available" : "Occupied";

        if (isAvailable) {
            // Add to table
            tableModel.addRow(new Object[]{name, room, checkIn, checkOut, status});
            roomObj.bookRoom(name, checkIn, checkOut);
            JOptionPane.showMessageDialog(this, "Guest Added");
        } else {
            JOptionPane.showMessageDialog(this, "Room is not available on the selected dates.");
        }
    }

    // Edit an existing guest
    private void editGuest(JTextField nameField, JTextField roomField, JTextField checkInField, JTextField checkOutField) {
        int selectedRow = guestTable.getSelectedRow();
        if (selectedRow != -1) {
            String roomNumber = tableModel.getValueAt(selectedRow, 1).toString();
            Room roomObj = rooms.get(Integer.parseInt(roomNumber));

            String name = nameField.getText();
            String checkIn = checkInField.getText();
            String checkOut = checkOutField.getText();

            // Validate dates
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            try {
                LocalDate.parse(checkIn, formatter);
                LocalDate.parse(checkOut, formatter);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Please enter valid dates in YYYY-MM-DD format.");
                return;
            }

            // Check if room is available
            boolean isAvailable = roomObj.isAvailableOnDate(checkIn);
            String status = isAvailable ? "Available" : "Occupied";

            if (isAvailable) {
                tableModel.setValueAt(name, selectedRow, 0);
                tableModel.setValueAt(roomNumber, selectedRow, 1);
                tableModel.setValueAt(checkIn, selectedRow, 2);
                tableModel.setValueAt(checkOut, selectedRow, 3);
                tableModel.setValueAt(status, selectedRow, 4);
                roomObj.bookRoom(name, checkIn, checkOut);
                JOptionPane.showMessageDialog(this, "Guest Updated");
            } else {
                JOptionPane.showMessageDialog(this, "Room is not available on the selected dates.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a guest to edit");
        }
    }

    // Delete selected guest
    private void deleteGuest() {
        int selectedRow = guestTable.getSelectedRow();
        if (selectedRow != -1) {
            tableModel.removeRow(selectedRow);
            JOptionPane.showMessageDialog(this, "Guest Deleted");
        } else {
            JOptionPane.showMessageDialog(this, "Please select a guest to delete");
        }
    }

    // Load room data for the hotel management system
    private void loadRoomsData() {
        rooms.put(101, new Room(101, new HashSet<>(Arrays.asList("2025-02-01", "2025-02-02"))));
        rooms.put(102, new Room(102, new HashSet<>(Arrays.asList("2025-02-02"))));
        rooms.put(103, new Room(103, new HashSet<>()));
        rooms.put(104, new Room(104, new HashSet<>(Arrays.asList("2025-03-31"))));
        rooms.put(105, new Room(105, new HashSet<>(Arrays.asList("2025-02-01"))));
    }

    // Custom renderer for room status
    class RoomStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = (String) table.getValueAt(row, 4); // Get the status from the last column

            if ("Available".equals(status)) {
                cell.setBackground(Color.GREEN);
            } else if ("Occupied".equals(status)) {
                cell.setBackground(Color.RED);
            } else {
                cell.setBackground(Color.WHITE);
            }

            return cell;
        }
    }

    // Room class
    public class Room {
        private int roomNumber;
        private Set<String> occupiedDates;

        public Room(int roomNumber, Set<String> occupiedDates) {
            this.roomNumber = roomNumber;
            this.occupiedDates = occupiedDates;
        }

        public boolean isAvailableOnDate(String date) {
            return !occupiedDates.contains(date);
        }

        public void bookRoom(String guestName, String checkInDate, String checkOutDate) {
            LocalDate start = LocalDate.parse(checkInDate);
            LocalDate end = LocalDate.parse(checkOutDate);
            while (!start.isAfter(end)) {
                occupiedDates.add(start.toString());
                start = start.plusDays(1);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelManagementScreen().setVisible(true));
    }
}
