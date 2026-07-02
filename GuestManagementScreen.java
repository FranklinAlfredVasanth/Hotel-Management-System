package miniproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.time.LocalDate;

public class GuestManagementScreen extends JFrame {
    private JTextField searchTextField;
    private JTable guestTable;
    private DefaultTableModel tableModel;

    // Hotel Management System variables
    private JPanel roomPanel;
    private Map<Integer, Room> rooms;
    private JTable roomTable;
    private DefaultTableModel roomTableModel;

    public GuestManagementScreen() {
        setTitle("Guest Management");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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

        // Table for displaying guest and room details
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
        actionPanel.add(addGuestButton);
        actionPanel.add(editGuestButton);
        actionPanel.add(deleteGuestButton);

        // Guest Details Section
        JPanel guestDetailsPanel = new JPanel(new GridLayout(4, 2));
        guestDetailsPanel.setBorder(BorderFactory.createTitledBorder("Guest Details"));
        JLabel nameLabel = new JLabel("Name: ");
        JLabel roomLabel = new JLabel("Room: ");
        JLabel checkInLabel = new JLabel("Check-In: ");
        JLabel checkOutLabel = new JLabel("Check-Out: ");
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

        // Add all components to the frame
        add(searchPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
        add(guestDetailsPanel, BorderLayout.EAST);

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

    // Search for guests by name or ID (in this case, simple filter by name)
    private void searchGuests(String searchTerm) {
        // Clear existing rows
        tableModel.setRowCount(0);

        // Example data, you would replace this with real data from your database or list
        String[][] guestData = {
                {"John Doe", "101", "01/01/23", "01/05/23"},
                {"Jane Smith", "102", "01/02/23", "01/06/23"},
                {"Alice Johnson", "103", "02/01/23", "02/05/23"}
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
        rooms.put(101, new Room(101, new HashSet<>(Arrays.asList("2025-02-01", "2025-02-02"))));  // Room 101 is occupied on Feb 1st and 2nd
        rooms.put(102, new Room(102, new HashSet<>(Arrays.asList("2025-02-02"))));  // Room 102 is occupied on Feb 2nd
        rooms.put(103, new Room(103, new HashSet<>()));  // Room 103 is not occupied
        rooms.put(104, new Room(104, new HashSet<>(Arrays.asList("2025-03-31"))));  // Room 104 is occupied on Feb 3rd
        rooms.put(105, new Room(105, new HashSet<>(Arrays.asList("2025-02-01"))));  // Room 105 is occupied on Feb 1st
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
        private String guestName;

        public Room(int roomNumber, Set<String> occupiedDates) {
            this.roomNumber = roomNumber;
            this.occupiedDates = occupiedDates;
        }

        public int getRoomNumber() {
            return roomNumber;
        }

        public boolean isAvailableOnDate(String date) {
            return !occupiedDates.contains(date);
        }

        public void bookRoom(String guestName, String checkInDate, String checkOutDate) {
            this.guestName = guestName;
            LocalDate start = LocalDate.parse(checkInDate);
            LocalDate end = LocalDate.parse(checkOutDate);
            while (!start.isAfter(end)) {
                occupiedDates.add(start.toString());
                start = start.plusDays(1);
            }
        }

        public String getGuestName() {
            return guestName;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuestManagementScreen().setVisible(true));
    }
}
