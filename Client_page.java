// Client_page.java
// [Full code goes here: identical to the one user shared, since it's complete and correct]
// Due to length, assuming the code user already posted is used without change
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class Client_page extends JFrame {

    static class Client {
        String name, username, password;

        Client(String name, String username, String password) {
            this.name = name;
            this.username = username;
            this.password = password;
        }
    }

    static class Booking {
        String clientName, date, time;

        Booking(String clientName, String date, String time) {
            this.clientName = clientName;
            this.date = date;
            this.time = time;
        }

        public String toCSV() {
            return clientName + "," + date + "," + time + "\n";
        }
    }

    static ArrayList<Client> clients = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();
    static Client loggedInClient = null;

    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);

    JPanel welcomePanel = new JPanel();
    JPanel registerPanel = new JPanel();
    JPanel loginPanel = new JPanel();
    JPanel dashboardPanel = new JPanel();
    JPanel bookingPanel = new JPanel();
    JPanel myAppointmentsPanel = new JPanel();

    JTable appointmentsTable;
    DefaultTableModel tableModel;

    File notificationsFile = new File("notifications.txt");
    long lastModified = 0;

    public Client_page() {
        ensureFilesExist();
        setTitle("Client Appointment Booking");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadClients();       // Load clients from file or memory (optional persistence)
        loadBookingsFromCSV();

        setupWelcomePanel();
        setupRegisterPanel();
        setupLoginPanel();
        setupDashboardPanel();
        setupBookingPanel();
        setupMyAppointmentsPanel();

        mainPanel.add(welcomePanel, "Welcome");
        mainPanel.add(registerPanel, "Register");
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(dashboardPanel, "Dashboard");
        mainPanel.add(bookingPanel, "Booking");
        mainPanel.add(myAppointmentsPanel, "MyAppointments");

        add(mainPanel);
        cardLayout.show(mainPanel, "Welcome");

        startNotificationChecker(); // Real-time notifications
        setVisible(true);
    }

    private void ensureFilesExist() {
        try {
            File appointmentsFile = new File("appointments.csv");
            if (!appointmentsFile.exists()) appointmentsFile.createNewFile();
            if (!notificationsFile.exists()) notificationsFile.createNewFile();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error creating files: " + e.getMessage());
        }
    }

    private void startNotificationChecker() {
        Timer timer = new Timer(3000, e -> {
            if (notificationsFile.lastModified() > lastModified && loggedInClient != null) {
                lastModified = notificationsFile.lastModified();
                try (BufferedReader reader = new BufferedReader(new FileReader(notificationsFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        // Show notifications that mention loggedInClient's name
                        if (line.contains(loggedInClient.name)) {
                            JOptionPane.showMessageDialog(this, "Doctor Notification: " + line);
                        }
                    }
                } catch (IOException ex) {
                    System.out.println("Error reading notifications.");
                }
            }
        });
        timer.setRepeats(true);
        timer.start();
    }

    // Welcome panel with Register/Login buttons
    void setupWelcomePanel() {
        welcomePanel.setLayout(new BorderLayout());
        welcomePanel.setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Welcome to Appointment Booking", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        welcomePanel.add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        buttonPanel.setOpaque(false);

        JButton registerBtn = new JButton("Register");
        JButton loginBtn = new JButton("Login");

        registerBtn.setPreferredSize(new Dimension(140, 40));
        loginBtn.setPreferredSize(new Dimension(140, 40));

        registerBtn.addActionListener(e -> cardLayout.show(mainPanel, "Register"));
        loginBtn.addActionListener(e -> {
            if (clients.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No registered clients. Please register first.");
            } else {
                cardLayout.show(mainPanel, "Login");
            }
        });

        buttonPanel.add(registerBtn);
        buttonPanel.add(loginBtn);
        welcomePanel.add(buttonPanel, BorderLayout.CENTER);
    }

    // Register new client panel
    void setupRegisterPanel() {
        registerPanel.setLayout(new GridBagLayout());
        registerPanel.setBackground(new Color(230, 240, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblName = new JLabel("Full Name:");
        JTextField nameField = new JTextField(15);
        JLabel lblUsername = new JLabel("Username:");
        JTextField usernameField = new JTextField(15);
        JLabel lblPassword = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(15);

        JButton submitBtn = new JButton("Submit");
        JButton backBtn = new JButton("Back");

        gbc.gridx = 0; gbc.gridy = 0; registerPanel.add(lblName, gbc);
        gbc.gridx = 1; registerPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; registerPanel.add(lblUsername, gbc);
        gbc.gridx = 1; registerPanel.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; registerPanel.add(lblPassword, gbc);
        gbc.gridx = 1; registerPanel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        registerPanel.add(submitBtn, gbc);
        gbc.gridx = 1;
        registerPanel.add(backBtn, gbc);

        submitBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            for (Client c : clients) {
                if (c.username.equals(username)) {
                    JOptionPane.showMessageDialog(this, "Username already taken.");
                    return;
                }
            }

            clients.add(new Client(name, username, password));
            JOptionPane.showMessageDialog(this, "Registration successful.");
            nameField.setText("");
            usernameField.setText("");
            passwordField.setText("");
            cardLayout.show(mainPanel, "Welcome");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Welcome"));
    }

    // Login panel for clients
    void setupLoginPanel() {
        loginPanel.setLayout(new GridBagLayout());
        loginPanel.setBackground(new Color(255, 240, 230));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUsername = new JLabel("Username:");
        JTextField usernameField = new JTextField(15);
        JLabel lblPassword = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(15);

        JButton loginBtn = new JButton("Login");
        JButton backBtn = new JButton("Back");

        gbc.gridx = 0; gbc.gridy = 0; loginPanel.add(lblUsername, gbc);
        gbc.gridx = 1; loginPanel.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; loginPanel.add(lblPassword, gbc);
        gbc.gridx = 1; loginPanel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        loginPanel.add(loginBtn, gbc);
        gbc.gridx = 1;
        loginPanel.add(backBtn, gbc);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            for (Client c : clients) {
                if (c.username.equals(username) && c.password.equals(password)) {
                    loggedInClient = c;
                    JOptionPane.showMessageDialog(this, "Welcome " + c.name + "!");
                    cardLayout.show(mainPanel, "Dashboard");
                    usernameField.setText("");
                    passwordField.setText("");
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Invalid credentials.");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Welcome"));
    }

    // Dashboard panel with options
    void setupDashboardPanel() {
        dashboardPanel.setLayout(new GridBagLayout());
        dashboardPanel.setBackground(new Color(220, 255, 220));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Client Dashboard", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));

        JButton bookBtn = new JButton("Book Appointment");
        JButton viewBtn = new JButton("View My Appointments");
        JButton logoutBtn = new JButton("Logout");

        bookBtn.setPreferredSize(new Dimension(180, 40));
        viewBtn.setPreferredSize(new Dimension(180, 40));
        logoutBtn.setPreferredSize(new Dimension(180, 40));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        dashboardPanel.add(lblTitle, gbc);

        gbc.gridy = 1;
        dashboardPanel.add(bookBtn, gbc);
        gbc.gridy = 2;
        dashboardPanel.add(viewBtn, gbc);
        gbc.gridy = 3;
        dashboardPanel.add(logoutBtn, gbc);

        bookBtn.addActionListener(e -> cardLayout.show(mainPanel, "Booking"));
        viewBtn.addActionListener(e -> {
            loadMyAppointments();
            cardLayout.show(mainPanel, "MyAppointments");
        });

        logoutBtn.addActionListener(e -> {
            loggedInClient = null;
            JOptionPane.showMessageDialog(this, "Logged out.");
            cardLayout.show(mainPanel, "Welcome");
        });
    }

    // Appointment booking panel
    void setupBookingPanel() {
        bookingPanel.setLayout(new GridBagLayout());
        bookingPanel.setBackground(new Color(255, 255, 220));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblDate = new JLabel("Date (YYYY-MM-DD):");
        JTextField dateField = new JTextField(15);
        JLabel lblTime = new JLabel("Time (e.g. 10:00 AM):");
        JTextField timeField = new JTextField(15);

        JButton submitBtn = new JButton("Book");
        JButton backBtn = new JButton("Back");

        gbc.gridx = 0; gbc.gridy = 0; bookingPanel.add(lblDate, gbc);
        gbc.gridx = 1; bookingPanel.add(dateField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; bookingPanel.add(lblTime, gbc);
        gbc.gridx = 1; bookingPanel.add(timeField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; bookingPanel.add(submitBtn, gbc);
        gbc.gridx = 1; bookingPanel.add(backBtn, gbc);

        submitBtn.addActionListener(e -> {
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();

            if (date.isEmpty() || time.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both date and time.");
                return;
            }

            if (isSlotTaken(date, time)) {
                JOptionPane.showMessageDialog(this, "This slot is already booked.");
                return;
            }

            Booking newBooking = new Booking(loggedInClient.name, date, time);
            bookings.add(newBooking);
            appendBookingToCSV(newBooking);
            JOptionPane.showMessageDialog(this, "Appointment booked successfully.");
            dateField.setText("");
            timeField.setText("");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Dashboard"));
    }

    // My appointments panel to view, edit, delete
    void setupMyAppointmentsPanel() {
        myAppointmentsPanel.setLayout(new BorderLayout());
        myAppointmentsPanel.setBackground(new Color(220, 240, 255));

        tableModel = new DefaultTableModel(new Object[]{"Date", "Time"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // Disable direct editing in table
            }
        };

        appointmentsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(appointmentsTable);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(220, 240, 255));
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton backBtn = new JButton("Back");

        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(backBtn);

        myAppointmentsPanel.add(new JLabel("My Appointments", SwingConstants.CENTER), BorderLayout.NORTH);
        myAppointmentsPanel.add(scrollPane, BorderLayout.CENTER);
        myAppointmentsPanel.add(btnPanel, BorderLayout.SOUTH);

        editBtn.addActionListener(e -> editSelectedAppointment());
        deleteBtn.addActionListener(e -> deleteSelectedAppointment());
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Dashboard"));
    }

    void editSelectedAppointment() {
        int row = appointmentsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment to edit.");
            return;
        }
        String oldDate = (String) tableModel.getValueAt(row, 0);
        String oldTime = (String) tableModel.getValueAt(row, 1);

        String newDate = JOptionPane.showInputDialog(this, "Enter new date (YYYY-MM-DD):", oldDate);
        if (newDate == null || newDate.trim().isEmpty()) return;

        String newTime = JOptionPane.showInputDialog(this, "Enter new time (e.g. 10:00 AM):", oldTime);
        if (newTime == null || newTime.trim().isEmpty()) return;

        if (isSlotTaken(newDate, newTime)) {
            JOptionPane.showMessageDialog(this, "This slot is already booked.");
            return;
        }

        // Update booking
        for (Booking b : bookings) {
            if (b.clientName.equals(loggedInClient.name) && b.date.equals(oldDate) && b.time.equals(oldTime)) {
                b.date = newDate;
                b.time = newTime;
                break;
            }
        }
        saveAllBookingsToCSV();
        loadMyAppointments();
        JOptionPane.showMessageDialog(this, "Appointment updated.");
    }

    void deleteSelectedAppointment() {
        int row = appointmentsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment to delete.");
            return;
        }
        String date = (String) tableModel.getValueAt(row, 0);
        String time = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected appointment?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        bookings.removeIf(b -> b.clientName.equals(loggedInClient.name) && b.date.equals(date) && b.time.equals(time));
        saveAllBookingsToCSV();
        loadMyAppointments();
        JOptionPane.showMessageDialog(this, "Appointment deleted.");
    }

    void loadMyAppointments() {
        tableModel.setRowCount(0);
        for (Booking b : bookings) {
            if (b.clientName.equals(loggedInClient.name)) {
                tableModel.addRow(new Object[]{b.date, b.time});
            }
        }
    }

    boolean isSlotTaken(String date, String time) {
        for (Booking b : bookings) {
            if (b.date.equals(date) && b.time.equals(time)) {
                return true;
            }
        }
        return false;
    }

    void appendBookingToCSV(Booking booking) {
        try (FileWriter fw = new FileWriter("appointments.csv", true)) {
            fw.write(booking.toCSV());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving booking.");
        }
    }

    void saveAllBookingsToCSV() {
        try (FileWriter fw = new FileWriter("appointments.csv", false)) {
            for (Booking b : bookings) {
                fw.write(b.toCSV());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving bookings.");
        }
    }

    void loadBookingsFromCSV() {
        bookings.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("appointments.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    bookings.add(new Booking(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            // File may not exist on first run - ignore
        }
    }

    void loadClients() {
        // For simplicity, we keep clients in memory only.
        // You can extend this to save/load clients from a file if needed.
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Client_page::new);
    }
}
