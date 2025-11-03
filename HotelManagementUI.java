import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class HotelManagementUI extends JFrame {
    // Database connection params - update as per your setup
    private static final String DB_URL = "jdbc:mysql://localhost:3306/HotelManagement";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "moheth"; // your DB password

    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Login/signup components
    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;

    private JTextField signupFirstNameField;
    private JTextField signupLastNameField;
    private JTextField signupEmailField;
    private JTextField signupPhoneField;
    private JPasswordField signupPasswordField;

    private int loggedInGuestID = -1;

    // Room Booking fields
    private JTextField rbNameField, rbAgeField, rbPeopleField, rbDaysField;
    private JComboBox<String> rbGenderCombo;
    private JComboBox<String> rbRoomTypeCombo;
    private JTextArea extrasSelectedArea;
    private JLabel priceSummaryLabel;

    // Room Status table
    private JTable roomStatusTable;

    // Cancel Booking field
    private JTextField cancelBookingIDField;
    private JLabel cancelStatusLabel;

    // Extra services selected and their prices
    private HashMap<String, Double> selectedExtras = new HashMap<>();

    // Rates per room type
    private HashMap<String, Double> roomRates = new HashMap<>();

    public HotelManagementUI() {
        setTitle("Hotel Management System");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Initialize room rates based on requirement
        roomRates.put("Mini", 1000.0);
        roomRates.put("Regular", 2000.0);
        roomRates.put("Deluxe", 3500.0);
        roomRates.put("Executive", 5000.0);
        roomRates.put("Presidential", 10000.0);

        initUI();
    }

    private void initUI() {
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Panels for different screens
        JPanel loginPanel = createLoginPanel();
        JPanel signupPanel = createSignupPanel();
        JPanel menuPanel = createMenuPanel();
        JPanel bookingPanel = createRoomBookingPanel();
        JPanel statusPanel = createRoomStatusPanel();
        JPanel cancelPanel = createCancelBookingPanel();

        mainPanel.add(loginPanel, "Login");
        mainPanel.add(signupPanel, "Signup");
        mainPanel.add(menuPanel, "Menu");
        mainPanel.add(bookingPanel, "Booking");
        mainPanel.add(statusPanel, "Status");
        mainPanel.add(cancelPanel, "Cancel");

        add(mainPanel);

        cardLayout.show(mainPanel, "Login");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel() {
            // Paint sunset gradient background
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(255, 94, 77); // reddish-orange
                Color color2 = new Color(252, 175, 69); // orange-yellow
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);

        JLabel title = new JLabel("Hotel Management Login");
        title.setBounds(320, 50, 300, 40);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.white);
        panel.add(title);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(280, 140, 80, 30);
        emailLabel.setForeground(Color.white);
        panel.add(emailLabel);

        loginEmailField = new JTextField();
        loginEmailField.setBounds(360, 140, 250, 30);
        panel.add(loginEmailField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(280, 190, 80, 30);
        passLabel.setForeground(Color.white);
        panel.add(passLabel);

        loginPasswordField = new JPasswordField();
        loginPasswordField.setBounds(360, 190, 250, 30);
        panel.add(loginPasswordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(360, 240, 120, 35);
        styleButton(loginBtn);
        panel.add(loginBtn);

        JButton goSignupBtn = new JButton("Signup");
        goSignupBtn.setBounds(490, 240, 120, 35);
        styleButton(goSignupBtn);
        panel.add(goSignupBtn);

        JLabel loginStatus = new JLabel("");
        loginStatus.setBounds(300, 280, 350, 25);
        loginStatus.setForeground(Color.yellow);
        panel.add(loginStatus);

        loginBtn.addActionListener(e -> {
            String email = loginEmailField.getText().trim();
            String password = new String(loginPasswordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                loginStatus.setText("Please enter both email and password.");
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                String sql = "SELECT GuestID, Passwd FROM Guests WHERE Email=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, email);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String pwDb = rs.getString("Passwd");
                    if (pwDb.equals(password)) {
                        loggedInGuestID = rs.getInt("GuestID");
                        loginStatus.setText("");
                        clearLoginFields();
                        loadRoomStatusData(); // pre-load status table
                        cardLayout.show(mainPanel, "Menu");
                    } else {
                        loginStatus.setText("Invalid password.");
                    }
                } else {
                    loginStatus.setText("No user found with this Email.");
                }

            } catch (SQLException ex) {
                loginStatus.setText("Database error: " + ex.getMessage());
            }
        });

        goSignupBtn.addActionListener(e -> {
            clearSignupFields();
            cardLayout.show(mainPanel, "Signup");
        });

        return panel;
    }

    private JPanel createSignupPanel() {
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(255, 94, 77);
                Color color2 = new Color(252, 175, 69);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);

        JLabel title = new JLabel("Signup for Hotel Management");
        title.setBounds(280, 30, 400, 40);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.white);
        panel.add(title);

        JLabel fnLabel = new JLabel("First Name:");
        fnLabel.setBounds(280, 90, 100, 30);
        fnLabel.setForeground(Color.white);
        panel.add(fnLabel);
        signupFirstNameField = new JTextField();
        signupFirstNameField.setBounds(390, 90, 220, 30);
        panel.add(signupFirstNameField);

        JLabel lnLabel = new JLabel("Last Name:");
        lnLabel.setBounds(280, 130, 100, 30);
        lnLabel.setForeground(Color.white);
        panel.add(lnLabel);
        signupLastNameField = new JTextField();
        signupLastNameField.setBounds(390, 130, 220, 30);
        panel.add(signupLastNameField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(280, 170, 100, 30);
        emailLabel.setForeground(Color.white);
        panel.add(emailLabel);
        signupEmailField = new JTextField();
        signupEmailField.setBounds(390, 170, 220, 30);
        panel.add(signupEmailField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(280, 210, 100, 30);
        phoneLabel.setForeground(Color.white);
        panel.add(phoneLabel);
        signupPhoneField = new JTextField();
        signupPhoneField.setBounds(390, 210, 220, 30);
        panel.add(signupPhoneField);

        JLabel pwLabel = new JLabel("Password:");
        pwLabel.setBounds(280, 250, 100, 30);
        pwLabel.setForeground(Color.white);
        panel.add(pwLabel);
        signupPasswordField = new JPasswordField();
        signupPasswordField.setBounds(390, 250, 220, 30);
        panel.add(signupPasswordField);

        JButton signupBtn = new JButton("Signup");
        signupBtn.setBounds(390, 300, 120, 35);
        styleButton(signupBtn);
        panel.add(signupBtn);

        JButton backToLoginBtn = new JButton("Back to Login");
        backToLoginBtn.setBounds(520, 300, 150, 35);
        styleButton(backToLoginBtn);
        panel.add(backToLoginBtn);

        JLabel signupStatus = new JLabel("");
        signupStatus.setBounds(280, 350, 400, 25);
        signupStatus.setForeground(Color.yellow);
        panel.add(signupStatus);

        signupBtn.addActionListener(e -> {
            String firstName = signupFirstNameField.getText().trim();
            String lastName = signupLastNameField.getText().trim();
            String email = signupEmailField.getText().trim();
            String phone = signupPhoneField.getText().trim();
            String password = new String(signupPasswordField.getPassword());

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                signupStatus.setText("Please fill all fields.");
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                // Check if email exists first
                PreparedStatement checkStmt = conn.prepareStatement("SELECT GuestID FROM Guests WHERE Email=?");
                checkStmt.setString(1, email);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    signupStatus.setText("Email already registered.");
                    return;
                }

                // Get max GuestID
                Statement maxStmt = conn.createStatement();
                ResultSet maxRs = maxStmt.executeQuery("SELECT COALESCE(MAX(GuestID),0) FROM Guests");
                int newGuestID = 1;
                if (maxRs.next()) newGuestID = maxRs.getInt(1) + 1;

                PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO Guests (GuestID, FirstName, LastName, Email, PhoneNumber, Passwd) VALUES (?, ?, ?, ?, ?, ?)"
                );
                insertStmt.setInt(1, newGuestID);
                insertStmt.setString(2, firstName);
                insertStmt.setString(3, lastName);
                insertStmt.setString(4, email);
                insertStmt.setString(5, phone);
                insertStmt.setString(6, password);
                insertStmt.executeUpdate();

                signupStatus.setText("Signup successful! Please login.");
                clearSignupFields();

            } catch (SQLException ex) {
                signupStatus.setText("Database error: " + ex.getMessage());
            }
        });

        backToLoginBtn.addActionListener(e -> {
            clearLoginFields();
            cardLayout.show(mainPanel, "Login");
        });

        return panel;
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(255, 94, 77);
                Color color2 = new Color(252, 175, 69);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);

        JLabel label = new JLabel("Welcome to Hotel Management System");
        label.setFont(new Font("Arial", Font.BOLD, 28));
        label.setForeground(Color.white);
        label.setBounds(180, 80, 600, 40);
        panel.add(label);

        JButton bookingBtn = new JButton("Room Booking");
        bookingBtn.setBounds(350, 160, 200, 45);
        styleButton(bookingBtn);
        panel.add(bookingBtn);

        JButton statusBtn = new JButton("Room Status");
        statusBtn.setBounds(350, 230, 200, 45);
        styleButton(statusBtn);
        panel.add(statusBtn);

        JButton cancelBtn = new JButton("Cancel Booking");
        cancelBtn.setBounds(350, 300, 200, 45);
        styleButton(cancelBtn);
        panel.add(cancelBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(350, 370, 200, 45);
        styleButton(logoutBtn);
        panel.add(logoutBtn);

        bookingBtn.addActionListener(e -> {
            clearRoomBookingFields();
            extrasSelectedArea.setText("");
            selectedExtras.clear();
            updatePriceSummary();
            cardLayout.show(mainPanel, "Booking");
        });

        statusBtn.addActionListener(e -> {
            loadRoomStatusData();
            cardLayout.show(mainPanel, "Status");
        });

        cancelBtn.addActionListener(e -> {
            cancelBookingIDField.setText("");
            cancelStatusLabel.setText("");
            cardLayout.show(mainPanel, "Cancel");
        });

        logoutBtn.addActionListener(e -> {
            loggedInGuestID = -1;
            clearLoginFields();
            cardLayout.show(mainPanel, "Login");
        });

        return panel;
    }

    private JPanel createRoomBookingPanel() {
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(255, 94, 77);
                Color color2 = new Color(252, 175, 69);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);

        JLabel title = new JLabel("Room Booking");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.white);
        title.setBounds(360, 10, 300, 40);
        panel.add(title);

        JLabel nameLabel = new JLabel("Name:");
        styleWhiteLabel(nameLabel);
        nameLabel.setBounds(40, 70, 100, 30);
        panel.add(nameLabel);

        rbNameField = new JTextField();
        rbNameField.setBounds(140, 70, 180, 30);
        panel.add(rbNameField);

        JLabel ageLabel = new JLabel("Age:");
        styleWhiteLabel(ageLabel);
        ageLabel.setBounds(40, 110, 100, 30);
        panel.add(ageLabel);

        rbAgeField = new JTextField();
        rbAgeField.setBounds(140, 110, 180, 30);
        panel.add(rbAgeField);

        JLabel genderLabel = new JLabel("Gender:");
        styleWhiteLabel(genderLabel);
        genderLabel.setBounds(40, 150, 100, 30);
        panel.add(genderLabel);

        rbGenderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        rbGenderCombo.setBounds(140, 150, 180, 30);
        panel.add(rbGenderCombo);

        JLabel peopleLabel = new JLabel("No. of People:");
        styleWhiteLabel(peopleLabel);
        peopleLabel.setBounds(40, 190, 100, 30);
        panel.add(peopleLabel);

        rbPeopleField = new JTextField();
        rbPeopleField.setBounds(140, 190, 180, 30);
        panel.add(rbPeopleField);

        JLabel daysLabel = new JLabel("No. of Days:");
        styleWhiteLabel(daysLabel);
        daysLabel.setBounds(40, 230, 100, 30);
        panel.add(daysLabel);

        rbDaysField = new JTextField();
        rbDaysField.setBounds(140, 230, 180, 30);
        panel.add(rbDaysField);

        JLabel roomTypeLabel = new JLabel("Room Type:");
        styleWhiteLabel(roomTypeLabel);
        roomTypeLabel.setBounds(40, 270, 100, 30);
        panel.add(roomTypeLabel);

        rbRoomTypeCombo = new JComboBox<>(new String[]{"Mini", "Regular", "Deluxe", "Executive", "Presidential"});
        rbRoomTypeCombo.setBounds(140, 270, 180, 30);
        panel.add(rbRoomTypeCombo);

        JButton extraBtn = new JButton("Extra");
        styleButton(extraBtn);
        extraBtn.setBounds(140, 310, 180, 30);
        panel.add(extraBtn);

        // Area to show selected extras
        extrasSelectedArea = new JTextArea();
        extrasSelectedArea.setBounds(350, 70, 400, 200);
        extrasSelectedArea.setEditable(false);
        extrasSelectedArea.setBorder(BorderFactory.createLineBorder(Color.black));
        panel.add(extrasSelectedArea);

        priceSummaryLabel = new JLabel("Total Price: ₹0");
        styleWhiteLabel(priceSummaryLabel);
        priceSummaryLabel.setBounds(350, 280, 400, 40);
        priceSummaryLabel.setFont(new Font("Arial", Font.BOLD, 22));
        panel.add(priceSummaryLabel);

        JButton confirmBtn = new JButton("Confirm Booking");
        styleButton(confirmBtn);
        confirmBtn.setBounds(360, 340, 170, 45);
        panel.add(confirmBtn);

        JButton backBtn = new JButton("Back to Menu");
        styleButton(backBtn);
        backBtn.setBounds(550, 340, 170, 45);
        panel.add(backBtn);

        extraBtn.addActionListener(e -> showExtraServicesDialog());
        rbRoomTypeCombo.addActionListener(e -> updatePriceSummary());
        rbDaysField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                updatePriceSummary();
            }
        });

        confirmBtn.addActionListener(e -> confirmBooking());
        backBtn.addActionListener(e -> {
            clearRoomBookingFields();
            extrasSelectedArea.setText("");
            selectedExtras.clear();
            updatePriceSummary();
            cardLayout.show(mainPanel, "Menu");
        });

        return panel;
    }

    private JPanel createRoomStatusPanel() {
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(255, 94, 77);
                Color color2 = new Color(252, 175, 69);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new BorderLayout());

        JLabel title = new JLabel("Room Status - Available Rooms");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.white);
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setBorder(new EmptyBorder(20, 0, 20, 0));
        panel.add(title, BorderLayout.NORTH);

        // Table to show room status
        roomStatusTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(roomStatusTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.black));
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton backBtn = new JButton("Back to Menu");
        styleButton(backBtn);
        backBtn.setPreferredSize(new Dimension(120, 40));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(255, 94, 77));
        bottomPanel.add(backBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCancelBookingPanel() {
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(255, 94, 77);
                Color color2 = new Color(252, 175, 69);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);

        JLabel title = new JLabel("Cancel Booking");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.white);
        title.setBounds(350, 50, 400, 40);
        panel.add(title);

        JLabel bookingIDLabel = new JLabel("Enter Booking ID:");
        styleWhiteLabel(bookingIDLabel);
        bookingIDLabel.setBounds(320, 140, 150, 30);
        panel.add(bookingIDLabel);

        cancelBookingIDField = new JTextField();
        cancelBookingIDField.setBounds(480, 140, 150, 30);
        panel.add(cancelBookingIDField);

        JButton cancelBtn = new JButton("Cancel Booking");
        styleButton(cancelBtn);
        cancelBtn.setBounds(480, 190, 150, 40);
        panel.add(cancelBtn);

        cancelStatusLabel = new JLabel("");
        cancelStatusLabel.setBounds(320, 240, 310, 30);
        cancelStatusLabel.setForeground(Color.yellow);
        panel.add(cancelStatusLabel);

        JButton backBtn = new JButton("Back to Menu");
        styleButton(backBtn);
        backBtn.setBounds(350, 300, 180, 45);
        panel.add(backBtn);

        cancelBtn.addActionListener(e -> {
            String bookingIDStr = cancelBookingIDField.getText().trim();
            if (bookingIDStr.isEmpty()) {
                cancelStatusLabel.setText("Please enter Booking ID.");
                return;
            }
            try {
                int bookingID = Integer.parseInt(bookingIDStr);
                cancelBooking(bookingID);
            } catch (NumberFormatException ex) {
                cancelStatusLabel.setText("Booking ID must be a number.");
            }
        });

        backBtn.addActionListener(e -> {
            cancelBookingIDField.setText("");
            cancelStatusLabel.setText("");
            cardLayout.show(mainPanel, "Menu");
        });

        return panel;
    }

    private void styleButton(JButton button) {
        button.setBackground(Color.black);
        button.setForeground(Color.white);
        button.setFocusPainted(false);
    }

    private void styleWhiteLabel(JLabel label) {
        label.setForeground(Color.white);
    }

    private void clearLoginFields() {
        loginEmailField.setText("");
        loginPasswordField.setText("");
    }

    private void clearSignupFields() {
        signupFirstNameField.setText("");
        signupLastNameField.setText("");
        signupEmailField.setText("");
        signupPhoneField.setText("");
        signupPasswordField.setText("");
    }

    private void clearRoomBookingFields() {
        rbNameField.setText("");
        rbAgeField.setText("");
        rbPeopleField.setText("");
        rbDaysField.setText("");
        rbGenderCombo.setSelectedIndex(0);
        rbRoomTypeCombo.setSelectedIndex(0);
    }

    private void showExtraServicesDialog() {
        JDialog extraDialog = new JDialog(this, "Extra Add-ons", true);
        extraDialog.setSize(400, 350);
        extraDialog.setLocationRelativeTo(this);
        extraDialog.setLayout(null);

        String[] services = {"Spa", "Candle light dinner", "Moon light dinner", "Laundry", "Sauna"};
        HashMap<String, Double> servicePrices = new HashMap<>();
        servicePrices.put("Spa", 1500.0);
        servicePrices.put("Candle light dinner", 1200.0);
        servicePrices.put("Moon light dinner", 1000.0);
        servicePrices.put("Laundry", 500.0);
        servicePrices.put("Sauna", 1300.0);

        JCheckBox[] serviceCheckboxes = new JCheckBox[services.length];
        for (int i = 0; i < services.length; i++) {
            serviceCheckboxes[i] = new JCheckBox(services[i] + " (₹" + servicePrices.get(services[i]) + ")");
            serviceCheckboxes[i].setBounds(50, 30 + i * 40, 300, 30);
            extraDialog.add(serviceCheckboxes[i]);
            // Initialize selection from previous
            if (selectedExtras.containsKey(services[i])) {
                serviceCheckboxes[i].setSelected(true);
            }
        }

        JButton saveBtn = new JButton("Save");
        saveBtn.setBounds(150, 260, 100, 35);
        saveBtn.setBackground(Color.black);
        saveBtn.setForeground(Color.white);
        extraDialog.add(saveBtn);

        saveBtn.addActionListener(e -> {
            selectedExtras.clear();
            for (int i = 0; i < services.length; i++) {
                if (serviceCheckboxes[i].isSelected()) {
                    selectedExtras.put(services[i], servicePrices.get(services[i]));
                }
            }
            updateExtrasTextArea();
            updatePriceSummary();
            extraDialog.dispose();
        });

        extraDialog.setVisible(true);
    }

    private void updateExtrasTextArea() {
        if (selectedExtras.isEmpty()) {
            extrasSelectedArea.setText("(No extras selected)");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Selected Extras:\n");
            selectedExtras.forEach((service, price) -> {
                sb.append(service).append(" : ₹").append(price).append("\n");
            });
            extrasSelectedArea.setText(sb.toString());
        }
    }

    private void updatePriceSummary() {
        try {
            String roomType = (String) rbRoomTypeCombo.getSelectedItem();
            double roomPrice = roomRates.getOrDefault(roomType, 0.0);
            int days = Integer.parseInt(rbDaysField.getText().trim());
            if (days < 1) days = 1;

            double extrasTotal = selectedExtras.values().stream().mapToDouble(Double::doubleValue).sum();

            double totalPrice = roomPrice * days + extrasTotal;
            priceSummaryLabel.setText("Total Price: ₹" + totalPrice);
        } catch (NumberFormatException e) {
            priceSummaryLabel.setText("Total Price: ₹0 (Invalid days)");
        }
    }

    private void confirmBooking() {
        String name = rbNameField.getText().trim();
        String ageStr = rbAgeField.getText().trim();
        String peopleStr = rbPeopleField.getText().trim();
        String daysStr = rbDaysField.getText().trim();
        String gender = (String) rbGenderCombo.getSelectedItem();
        String roomType = (String) rbRoomTypeCombo.getSelectedItem();

        if (name.isEmpty() || ageStr.isEmpty() || peopleStr.isEmpty() || daysStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all booking fields.");
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);
            int people = Integer.parseInt(peopleStr);
            int days = Integer.parseInt(daysStr);
            if (age < 0 || people < 1 || days < 1) {
                JOptionPane.showMessageDialog(this, "Invalid input values (age ≥0, people ≥1, days ≥1).");
                return;
            }

            // Use loggedInGuestID for guest; name is for booking info display only here
            if (loggedInGuestID == -1) {
                JOptionPane.showMessageDialog(this, "Please login first.");
                return;
            }

            // Find available room number of requested type
            int roomNumber = findAvailableRoom(roomType);
            if (roomNumber == -1) {
                JOptionPane.showMessageDialog(this, "No available rooms for selected type.");
                return;
            }

            double roomPrice = roomRates.get(roomType);
            double extrasTotal = selectedExtras.values().stream().mapToDouble(Double::doubleValue).sum();
            double roomTotalCost = roomPrice * days;
            double grandTotal = roomTotalCost + extrasTotal;

            // Dates: use current date for check-in, check-out calculation based on days
            java.sql.Date checkInDate = new java.sql.Date(System.currentTimeMillis());
            long checkoutMillis = System.currentTimeMillis() + (long) days * 24 * 60 * 60 * 1000;
            java.sql.Date checkOutDate = new java.sql.Date(checkoutMillis);

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                conn.setAutoCommit(false);

                // Get max BookingID
                Statement maxStmt = conn.createStatement();
                ResultSet maxRs = maxStmt.executeQuery("SELECT COALESCE(MAX(BookingID),0) FROM Bookings");
                int newBookingID = 1;
                if (maxRs.next()) newBookingID = maxRs.getInt(1) + 1;

                // Insert booking
                PreparedStatement insertBooking = conn.prepareStatement(
                        "INSERT INTO Bookings (BookingID, GuestID, RoomNumber, CheckInDate, CheckOutDate, RoomTotalCost, ServiceTotalCost, GrandTotal) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                );
                insertBooking.setInt(1, newBookingID);
                insertBooking.setInt(2, loggedInGuestID);
                insertBooking.setInt(3, roomNumber);
                insertBooking.setDate(4, checkInDate);
                insertBooking.setDate(5, checkOutDate);
                insertBooking.setDouble(6, roomTotalCost);
                insertBooking.setDouble(7, extrasTotal);
                insertBooking.setDouble(8, grandTotal);
                insertBooking.executeUpdate();

                // Update room status to booked (e.g., "Occupied")
                PreparedStatement updateRoomStatus = conn.prepareStatement("UPDATE Rooms SET Status='Occupied' WHERE RoomNumber=?");
                updateRoomStatus.setInt(1, roomNumber);
                updateRoomStatus.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this, "Booking Confirmed! Booking ID: " + newBookingID);

                clearRoomBookingFields();
                selectedExtras.clear();
                extrasSelectedArea.setText("");
                updatePriceSummary();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error during booking: " + e.getMessage());
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age, People, and Days must be valid numbers.");
        }
    }

    private int findAvailableRoom(String roomType) {
        int roomNumber = -1;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT RoomNumber FROM Rooms WHERE RoomType=? AND Status='Available' LIMIT 1"
            );
            ps.setString(1, roomType);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                roomNumber = rs.getInt("RoomNumber");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return roomNumber;
    }

    private void loadRoomStatusData() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String sql = "SELECT RoomType, COUNT(*) AS AvailableRooms FROM Rooms WHERE Status='Available' GROUP BY RoomType";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            // Room types in order
            String[] roomTypes = {"Mini", "Regular", "Deluxe", "Executive", "Presidential"};

            // Prepare model
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Room Type");
            model.addColumn("Available Rooms");

            // Fill model with counts, zero for missing
            for (String rt : roomTypes) {
                model.addRow(new Object[]{rt, 0});
            }

            // Update counts from DB results
            while (rs.next()) {
                String type = rs.getString("RoomType");
                int count = rs.getInt("AvailableRooms");
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (model.getValueAt(i, 0).equals(type)) {
                        model.setValueAt(count, i, 1);
                        break;
                    }
                }
            }

            roomStatusTable.setModel(model);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading room status: " + e.getMessage());
        }
    }

    private void cancelBooking(int bookingID) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            // Find booking to get room number
            PreparedStatement findBooking = conn.prepareStatement("SELECT RoomNumber FROM Bookings WHERE BookingID=?");
            findBooking.setInt(1, bookingID);
            ResultSet rs = findBooking.executeQuery();

            if (!rs.next()) {
                cancelStatusLabel.setText("Booking ID not found.");
                return;
            }
            int roomNumber = rs.getInt("RoomNumber");

            conn.setAutoCommit(false);

            // Delete booking
            PreparedStatement deleteBooking = conn.prepareStatement("DELETE FROM Bookings WHERE BookingID=?");
            deleteBooking.setInt(1, bookingID);
            deleteBooking.executeUpdate();

            // Set room status "Available"
            PreparedStatement updateRoom = conn.prepareStatement("UPDATE Rooms SET Status='Available' WHERE RoomNumber=?");
            updateRoom.setInt(1, roomNumber);
            updateRoom.executeUpdate();

            conn.commit();

            cancelStatusLabel.setText("Booking cancelled successfully.");

        } catch (SQLException e) {
            cancelStatusLabel.setText("Error cancelling booking: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Load JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "MySQL JDBC Driver not found.");
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            new HotelManagementUI().setVisible(true);
        });
    }
}
