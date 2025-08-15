// Doctor_page.java
// This version includes doctor registration, login, appointment viewing, and sending real-time notifications to clients

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class Doctor_page extends JFrame {
    static class Doctor {
        String name;
        String username;
        String password;

        Doctor(String name, String username, String password) {
            this.name = name;
            this.username = username;
            this.password = password;
        }
    }

    ArrayList<Doctor> doctors = new ArrayList<>();
    Doctor loggedInDoctor = null;

    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);

    JPanel welcomePanel = new JPanel();
    JPanel registerPanel = new JPanel();
    JPanel loginPanel = new JPanel();
    JPanel dashboardPanel = new JPanel();
    JPanel appointmentsPanel = new JPanel();

    JTable appointmentsTable;
    DefaultTableModel tableModel;

    File appointmentsFile = new File("appointments.csv");
    File notificationsFile = new File("notifications.txt");

    public Doctor_page() {
        ensureFilesExist();
        setTitle("Doctor Page");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setupWelcomePanel();
        setupRegisterPanel();
        setupLoginPanel();
        setupDashboardPanel();
        setupAppointmentsPanel();

        mainPanel.add(welcomePanel, "Welcome");
        mainPanel.add(registerPanel, "Register");
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(dashboardPanel, "Dashboard");
        mainPanel.add(appointmentsPanel, "Appointments");

        add(mainPanel);
        cardLayout.show(mainPanel, "Welcome");
        setVisible(true);
    }

    private void ensureFilesExist() {
        try {
            if (!appointmentsFile.exists()) appointmentsFile.createNewFile();
            if (!notificationsFile.exists()) notificationsFile.createNewFile();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error creating files.");
        }
    }

    void setupWelcomePanel() {
        welcomePanel.setLayout(new BorderLayout());
        welcomePanel.setBackground(new Color(240, 248, 255));
        JLabel title = new JLabel("Welcome Doctor", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);

        JButton registerBtn = new JButton("Register");
        JButton loginBtn = new JButton("Login");

        registerBtn.addActionListener(e -> cardLayout.show(mainPanel, "Register"));
        loginBtn.addActionListener(e -> {
            if (doctors.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No registered doctors. Please register first.");
            } else {
                cardLayout.show(mainPanel, "Login");
            }
        });

        buttonPanel.add(registerBtn);
        buttonPanel.add(loginBtn);

        welcomePanel.add(title, BorderLayout.NORTH);
        welcomePanel.add(buttonPanel, BorderLayout.CENTER);
    }

    void setupRegisterPanel() {
        registerPanel.setLayout(new GridLayout(5, 2, 10, 10));
        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton submitBtn = new JButton("Submit");
        JButton backBtn = new JButton("Back");

        registerPanel.add(new JLabel("Full Name:"));
        registerPanel.add(nameField);
        registerPanel.add(new JLabel("Username:"));
        registerPanel.add(usernameField);
        registerPanel.add(new JLabel("Password:"));
        registerPanel.add(passwordField);
        registerPanel.add(submitBtn);
        registerPanel.add(backBtn);

        submitBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            for (Doctor d : doctors) {
                if (d.username.equals(username)) {
                    JOptionPane.showMessageDialog(this, "Username already taken.");
                    return;
                }
            }

            doctors.add(new Doctor(name, username, password));
            JOptionPane.showMessageDialog(this, "Registration successful.");
            cardLayout.show(mainPanel, "Welcome");

            nameField.setText("");
            usernameField.setText("");
            passwordField.setText("");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Welcome"));
    }

    void setupLoginPanel() {
        loginPanel.setLayout(new GridLayout(4, 2, 10, 10));
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton backBtn = new JButton("Back");

        loginPanel.add(new JLabel("Username:"));
        loginPanel.add(usernameField);
        loginPanel.add(new JLabel("Password:"));
        loginPanel.add(passwordField);
        loginPanel.add(loginBtn);
        loginPanel.add(backBtn);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            for (Doctor d : doctors) {
                if (d.username.equals(username) && d.password.equals(password)) {
                    loggedInDoctor = d;
                    JOptionPane.showMessageDialog(this, "Welcome Dr. " + d.name + "!");
                    cardLayout.show(mainPanel, "Dashboard");
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Invalid credentials.");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Welcome"));
    }

    void setupDashboardPanel() {
        dashboardPanel.setLayout(new GridLayout(4, 1, 20, 20));
        JButton viewBtn = new JButton("View Appointments");
        JButton logoutBtn = new JButton("Logout");

        dashboardPanel.add(new JLabel("Doctor Dashboard", SwingConstants.CENTER));
        dashboardPanel.add(viewBtn);
        dashboardPanel.add(new JLabel(""));
        dashboardPanel.add(logoutBtn);

        viewBtn.addActionListener(e -> {
            loadAppointments();
            cardLayout.show(mainPanel, "Appointments");
        });

        logoutBtn.addActionListener(e -> {
            loggedInDoctor = null;
            JOptionPane.showMessageDialog(this, "Logged out.");
            cardLayout.show(mainPanel, "Welcome");
        });
    }

    void setupAppointmentsPanel() {
        appointmentsPanel.setLayout(new BorderLayout());
        String[] columns = {"Client", "Date", "Time"};
        tableModel = new DefaultTableModel(columns, 0);
        appointmentsTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(appointmentsTable);
        JPanel buttonsPanel = new JPanel();

        JButton notifyBtn = new JButton("Notify Client");
        JButton backBtn = new JButton("Back");

        buttonsPanel.add(notifyBtn);
        buttonsPanel.add(backBtn);

        appointmentsPanel.add(new JLabel("Appointments", SwingConstants.CENTER), BorderLayout.NORTH);
        appointmentsPanel.add(scrollPane, BorderLayout.CENTER);
        appointmentsPanel.add(buttonsPanel, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Dashboard"));

        notifyBtn.addActionListener(e -> {
            int row = appointmentsTable.getSelectedRow();
            if (row == -1) return;
            String clientName = (String) tableModel.getValueAt(row, 0);
            String date = (String) tableModel.getValueAt(row, 1);
            String time = (String) tableModel.getValueAt(row, 2);

            String message = JOptionPane.showInputDialog(this, "Enter message for " + clientName);
            if (message != null && !message.trim().isEmpty()) {
                try (FileWriter fw = new FileWriter(notificationsFile, true)) {
                    fw.write("To " + clientName + ": " + message + " (" + date + " " + time + ")
");
                    JOptionPane.showMessageDialog(this, "Notification sent.");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error sending notification.");
                }
            }
        });
    }

    void loadAppointments() {
        tableModel.setRowCount(0);
        try (BufferedReader br = new BufferedReader(new FileReader(appointmentsFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    tableModel.addRow(parts);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading appointments.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Doctor_page::new);
    }
}