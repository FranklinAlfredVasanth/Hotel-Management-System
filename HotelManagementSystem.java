package miniproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.time.LocalDate;

public class HotelManagementSystem {
    private JFrame frame;
    private JPanel calendarPanel;
    private JLabel monthLabel;
    private JButton prevButton;
    private JButton nextButton;
    private JComboBox<String> monthComboBox;
    private JComboBox<Integer> yearComboBox;
    private JLabel selectedDateLabel;
    private Calendar calendar;
    private int currentYear, currentMonth;

    // Clock-related variables
    private AnalogClock clock;

    // Hotel Management System variables
    private JPanel roomPanel;
    private Map<Integer, Room> rooms;
    private JTable roomTable;
    private DefaultTableModel roomTableModel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelManagementSystem().createAndShowGUI());
    }

    public HotelManagementSystem() {
        // Initialize calendar variables
        calendar = Calendar.getInstance();
        currentYear = calendar.get(Calendar.YEAR);
        currentMonth = calendar.get(Calendar.MONTH);

        // Initialize analog clock
        clock = new AnalogClock();

        // Initialize JFrame
        frame = new JFrame("Calendar and Hotel Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1500, 800);  // Set a larger window for both clock and calendar
        frame.setLayout(null);

        // Initialize hotel rooms data
        rooms = new HashMap<>();
        loadRoomsData();
    }

    public void createAndShowGUI() {
        // Calendar panel setup at the bottom-right corner
        calendarPanel = new JPanel();
        calendarPanel.setLayout(new GridLayout(0, 7));  // 7 columns to represent 7 days of the week
        calendarPanel.setBounds(1000, 350, 350, 250);  // Positioning calendar at bottom-right
        frame.add(calendarPanel);

        // Combo boxes for month and year selection
        JPanel comboBoxPanel = new JPanel();
        monthComboBox = new JComboBox<>();
        monthComboBox.addItem("January");
        monthComboBox.addItem("February");
        monthComboBox.addItem("March");
        monthComboBox.addItem("April");
        monthComboBox.addItem("May");
        monthComboBox.addItem("June");
        monthComboBox.addItem("July");
        monthComboBox.addItem("August");
        monthComboBox.addItem("September");
        monthComboBox.addItem("October");
        monthComboBox.addItem("November");
        monthComboBox.addItem("December");
        monthComboBox.setSelectedIndex(currentMonth);
        monthComboBox.addActionListener(e -> updateCalendarFromComboBoxes());

        yearComboBox = new JComboBox<>();
        for (int i = currentYear - 10; i <= currentYear + 10; i++) {
            yearComboBox.addItem(i);
        }
        yearComboBox.setSelectedItem(currentYear);
        yearComboBox.addActionListener(e -> updateCalendarFromComboBoxes());

        comboBoxPanel.add(monthComboBox);
        comboBoxPanel.add(yearComboBox);
        comboBoxPanel.setBounds(1000, 300, 350, 40);  // Positioning combo boxes above the calendar
        frame.add(comboBoxPanel);

        // Label to display the selected date
        selectedDateLabel = new JLabel("Selected Date: ", SwingConstants.LEFT);
        selectedDateLabel.setBounds(1000, 670, 200, 30);  // Positioning date label at the bottom-right
        frame.add(selectedDateLabel);

        // Add the navigation buttons (prev/next month)
        JPanel navigationPanel = new JPanel();
        prevButton = new JButton("<");
        nextButton = new JButton(">");
        prevButton.addActionListener(e -> showPreviousMonth());
        nextButton.addActionListener(e -> showNextMonth());
        navigationPanel.add(prevButton);
        navigationPanel.add(nextButton);
        navigationPanel.setBounds(1100, 620, 150, 50);  // Positioning navigation panel
        frame.add(navigationPanel);

        updateCalendar();  // Initial calendar update

        // Analog clock setup at the top-right corner
        clock.setBounds(1050, 5, 200, 200);  // Positioning the analog clock at the top-right corner
        frame.add(clock);

        // Set up the hotel room management table
        roomTableModel = new DefaultTableModel(new String[]{"Room Number", "Status", "Guest Name"}, 0);
        roomTable = new JTable(roomTableModel);
        roomTable.setDefaultRenderer(Object.class, new RoomStatusRenderer()); // Set custom renderer
        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBounds(500, 350, 350, 250);  // Positioning room table
        frame.add(scrollPane);

        // Initialize the hotel room status for the default date (today)
        updateRoomStatusForSelectedDate(LocalDate.now().toString());

        frame.setVisible(true);
    }

    private void loadRoomsData() {
        rooms.put(101, new Room(101, new HashSet<>(Arrays.asList("2025-02-01", "2025-02-02"))));
        rooms.put(102, new Room(102, new HashSet<>(Arrays.asList("2025-02-02"))));
        rooms.put(103, new Room(103, new HashSet<>()));  // Room 103 is not occupied
        rooms.put(104, new Room(104, new HashSet<>(Arrays.asList("2025-03-31"))));
        rooms.put(105, new Room(105, new HashSet<>(Arrays.asList("2025-02-01"))));
    }

    private void updateCalendar() {
        if (monthLabel != null) {
            frame.remove(monthLabel);
        }

        String monthName = calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault());
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        monthLabel = new JLabel(dayOfMonth + " " + monthName + " " + currentYear + "  ", SwingConstants.CENTER);

        monthLabel.setBounds(1050, 0, 250, 30);
        frame.add(monthLabel);

        calendarPanel.removeAll();

        calendar.set(currentYear, currentMonth, 1);
        int firstDayOfMonth = calendar.get(Calendar.DAY_OF_WEEK);  
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        String[] dayNames = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
        for (String dayName : dayNames) {
            calendarPanel.add(new JLabel(dayName, SwingConstants.CENTER));
        }

        int firstDayOffset = firstDayOfMonth - 1;
        for (int i = 0; i < firstDayOffset; i++) {
            calendarPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            final int selectedDay = day;
            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.addActionListener(e -> updateSelectedDate(selectedDay));
            calendarPanel.add(dayButton);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private void updateSelectedDate(int day) {
        String selectedDate = currentYear + "-" + (currentMonth + 1) + "-" + day;
        selectedDateLabel.setText("Selected Date: " + selectedDate);
        updateRoomStatusForSelectedDate(selectedDate);
    }

    private void updateRoomStatusForSelectedDate(String selectedDate) {
        String[] dateParts = selectedDate.split("-");
        String year = dateParts[0];
        String month = dateParts[1].length() == 1 ? "0" + dateParts[1] : dateParts[1];
        String day = dateParts[2].length() == 1 ? "0" + dateParts[2] : dateParts[2];

        String formattedDate = year + "-" + month + "-" + day;

        LocalDate selectedLocalDate = LocalDate.parse(formattedDate);
        LocalDate today = LocalDate.now();

        roomTableModel.setRowCount(0);

        if (selectedLocalDate.isBefore(today)) {
            for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
                Room room = entry.getValue();
                if (!room.isAvailableOnDate(formattedDate)) {
                    roomTableModel.addRow(new Object[]{room.getRoomNumber(), "Occupied", room.getGuestName()});
                }
            }
        } else {
            for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
                Room room = entry.getValue();
                String status = room.isAvailableOnDate(formattedDate) ? "Available" : "Occupied";
                String guestName = room.isAvailableOnDate(formattedDate) ? "" : room.getGuestName();
                roomTableModel.addRow(new Object[]{room.getRoomNumber(), status, guestName});
            }
        }

        roomTable.revalidate();
        roomTable.repaint();
    }

    private void updateCalendarFromComboBoxes() {
        currentMonth = monthComboBox.getSelectedIndex();
        currentYear = (int) yearComboBox.getSelectedItem();
        updateCalendar();
    }

    private void showPreviousMonth() {
        currentMonth--;
        if (currentMonth < 0) {
            currentMonth = 11;
            currentYear--;
        }
        monthComboBox.setSelectedIndex(currentMonth);
        yearComboBox.setSelectedItem(currentYear);
        updateCalendar();
    }

    private void showNextMonth() {
        currentMonth++;
        if (currentMonth > 11) {
            currentMonth = 0;
            currentYear++;
        }
        monthComboBox.setSelectedIndex(currentMonth);
        yearComboBox.setSelectedItem(currentYear);
        updateCalendar();
    }

    public class AnalogClock extends JPanel {
        private Calendar calendar;

        public AnalogClock() {
            calendar = Calendar.getInstance();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Calendar time = Calendar.getInstance();
            int hour = time.get(Calendar.HOUR_OF_DAY);
            int minute = time.get(Calendar.MINUTE);
            int second = time.get(Calendar.SECOND);

            if (hour > 12) {
                hour -= 12;
            }

            g.setColor(Color.black);
            g.fillOval(50, 50, 150, 150);

            g.setColor(Color.white);
            g.fillOval(55, 55, 140, 140);

            for (int i = 1; i <= 12; i++) {
                double angle = Math.toRadians((i - 15) * 30);
                int x = (int)(Math.cos(angle) * 60) + 125;
                int y = (int)(Math.sin(angle) * 60) + 125;
                g.setColor(Color.black);
                g.drawString(String.valueOf(i), x - 10, y + 5);
            }

            double angle;
            int x, y;

            angle = Math.toRadians((15 - second) * 6);
            x = (int)(Math.cos(angle) * 70);
            y = (int)(Math.sin(angle) * 70);
            g.setColor(Color.red);
            g.drawLine(125, 125, 125 + x, 125 - y);

            angle = Math.toRadians((15 - minute) * 6);
            x = (int)(Math.cos(angle) * 50);
            y = (int)(Math.sin(angle) * 50);
            g.setColor(Color.blue);
            g.drawLine(125, 125, 125 + x, 125 - y);

            angle = Math.toRadians((15 - (hour * 5)) * 6);
            x = (int)(Math.cos(angle) * 35);
            y = (int)(Math.sin(angle) * 35);
            g.setColor(Color.black);
            g.drawLine(125, 125, 125 + x, 125 - y);
        }
    }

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

    public class RoomStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = (String) table.getValueAt(row, 1);
            if (status.equals("Occupied")) {
                cell.setBackground(Color.RED);
            } else {
                cell.setBackground(Color.GREEN);
            }
            return cell;
        }
    }
}
