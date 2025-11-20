package system;
import javax.swing.table.DefaultTableModel;

import model.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CarRentalGUI extends JFrame {
    private List<Car> cars;
    private List<Customer> customers;
    private List<Rental> rentals;
    private List<User> users;

    private JPanel mainPanel;
    private CardLayout cardLayout;
    private DefaultTableModel rentalsModel;
    private static final String RENTALS_PANEL = "Rentals";

    // Panel Identifiers
    private static final String LOGIN_PANEL = "Login";
    private static final String MENU_PANEL = "Menu";
    private static final String RENT_PANEL = "Rent";
    private static final String RETURN_PANEL = "Return";

    public CarRentalGUI() {
        // 1. Load Data using your existing FileManager
        cars = FileManager.loadCars();
        customers = FileManager.loadCustomers();
        users = FileManager.loadUsers();
        rentals = FileManager.loadRentals(cars, customers);

        // Initialize default cars if empty
        if (cars.isEmpty()) {
            cars.add(new Car("C001", "Toyota", "Camry", 60.0));
            cars.add(new Car("C002", "Honda", "Accord", 70.0));
            cars.add(new Car("C003", "Toyota", "Mark", 150.0));
            cars.add(new Car("C004", "Toyota", "Supra", 300.0));
            cars.add(new Car("C005", "Nissan", "GTR", 310.0));
            FileManager.saveCars(cars);
        }

        // 2. Setup Main Frame
        setTitle("Car Rental Software 1.2");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // 3. Add Screens
        mainPanel.add(createLoginPanel(), LOGIN_PANEL);
        mainPanel.add(createMenuPanel(), MENU_PANEL);
        mainPanel.add(createRentPanel(), RENT_PANEL);
        mainPanel.add(createReturnPanel(), RETURN_PANEL);
        mainPanel.add(createRentalsPanel(), RENTALS_PANEL);

        add(mainPanel);

        // Show Login Screen First
        cardLayout.show(mainPanel, LOGIN_PANEL);
    }

    // --- SCREEN 1: LOGIN ---
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        panel.add(registerButton);
        panel.add(loginButton);

        // Login Action
        loginButton.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());

            boolean authenticated = users.stream()
                    .anyMatch(u -> u.getEmail().equals(email) && u.getPassword().equals(pass));

            if (authenticated) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                cardLayout.show(mainPanel, MENU_PANEL);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials.");
            }
        });

        // Register Action
        registerButton.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());
            if (User.isValidEmail(email)) {
                users.add(new User(email, pass));
                FileManager.saveUsers(users);
                JOptionPane.showMessageDialog(this, "User Registered! You can now login.");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Email Format.");
            }
        });

        return panel;
    }

    // --- SCREEN 2: MAIN MENU ---

    private JPanel createMenuPanel() {
        // Changed rows to 5 to fit the new button
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));

        JButton rentBtn = new JButton("Rent a Car");
        JButton returnBtn = new JButton("Return a Car");
        JButton viewRentalsBtn = new JButton("View Active Rentals"); // <--- New Button
        JButton logoutBtn = new JButton("Logout & Save");

        rentBtn.addActionListener(e -> refreshRentPanel());
        returnBtn.addActionListener(e -> cardLayout.show(mainPanel, RETURN_PANEL));

        // Action for the new button
        viewRentalsBtn.addActionListener(e -> {
            refreshRentalsTable(); // Load latest data
            cardLayout.show(mainPanel, RENTALS_PANEL); // Switch screen
        });

        logoutBtn.addActionListener(e -> {
            saveAllData();
            cardLayout.show(mainPanel, LOGIN_PANEL);
        });

        panel.add(new JLabel("Main Menu", SwingConstants.CENTER));
        panel.add(rentBtn);
        panel.add(returnBtn);
        panel.add(viewRentalsBtn); // <--- Add button to panel
        panel.add(logoutBtn);

        return panel;
    }

    // --- SCREEN 3: RENT CAR ---
    private JPanel rentPanelContainer;
    private JComboBox<String> carComboBox;

    private JPanel createRentPanel() {
        rentPanelContainer = new JPanel(new GridLayout(6, 2, 10, 10));
        rentPanelContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField daysField = new JTextField();
        carComboBox = new JComboBox<>();
        JButton rentButton = new JButton("Confirm Rental");
        JButton backButton = new JButton("Back");

        rentPanelContainer.add(new JLabel("Your Name:"));
        rentPanelContainer.add(nameField);
        rentPanelContainer.add(new JLabel("Your Email:"));
        rentPanelContainer.add(emailField);
        rentPanelContainer.add(new JLabel("Select Car:"));
        rentPanelContainer.add(carComboBox);
        rentPanelContainer.add(new JLabel("Days:"));
        rentPanelContainer.add(daysField);
        rentPanelContainer.add(backButton);
        rentPanelContainer.add(rentButton);

        backButton.addActionListener(e -> cardLayout.show(mainPanel, MENU_PANEL));

        rentButton.addActionListener(e -> {
            try {
                String selectedCarStr = (String) carComboBox.getSelectedItem();
                if (selectedCarStr == null) return;

                String carId = selectedCarStr.split(" - ")[0];
                int days = Integer.parseInt(daysField.getText());

                Car selectedCar = cars.stream()
                        .filter(c -> c.getCarId().equals(carId))
                        .findFirst().orElse(null);

                if (selectedCar != null) {
                    Customer customer = new Customer("CUS" + (customers.size() + 1), nameField.getText(), emailField.getText());
                    customers.add(customer);

                    selectedCar.rent();
                    rentals.add(new Rental(selectedCar, customer, days));

                    saveAllData(); // Save immediately
                    JOptionPane.showMessageDialog(this, "Car Rented! Price: $" + selectedCar.calculatePrice(days));
                    cardLayout.show(mainPanel, MENU_PANEL);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid number of days.");
            }
        });

        return rentPanelContainer;
    }

    // Helper to update the dropdown with only available cars
    private void refreshRentPanel() {
        carComboBox.removeAllItems();
        for (Car c : cars) {
            if (c.isAvailable()) {
                carComboBox.addItem(c.getCarId() + " - " + c.getBrand() + " " + c.getModel());
            }
        }
        cardLayout.show(mainPanel, RENT_PANEL);
    }
    // --- SCREEN 4: RETURN CAR ---
    private JPanel createReturnPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JTextField carIdField = new JTextField();
        JButton returnButton = new JButton("Return Car");
        JButton backButton = new JButton("Back");

        panel.add(new JLabel("Enter Car ID to Return:"));
        panel.add(carIdField);
        panel.add(backButton);
        panel.add(returnButton);

        backButton.addActionListener(e -> cardLayout.show(mainPanel, MENU_PANEL));

        returnButton.addActionListener(e -> {
            String id = carIdField.getText();
            Rental rentalToRemove = null;

            for (Rental r : rentals) {
                if (r.getCar().getCarId().equals(id)) {
                    r.getCar().returnCar();
                    rentalToRemove = r;
                    break;
                }
            }

            if (rentalToRemove != null) {
                rentals.remove(rentalToRemove);
                saveAllData();
                JOptionPane.showMessageDialog(this, "Car Returned Successfully!");
                cardLayout.show(mainPanel, MENU_PANEL);
            } else {
                JOptionPane.showMessageDialog(this, "Rental not found.");
            }
        });

        return panel;
    } // <--- MAKE SURE THIS BRACE IS HERE

    // --- SCREEN 5: ACTIVE RENTALS TABLE ---
    private JPanel createRentalsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 1. Define Column Names
        String[] columns = {"Car ID", "Brand", "Customer Name", "Days", "Total Price"};

        // 2. Create the Table Model (Data holder)
        rentalsModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(rentalsModel);

        // 3. Add Table to a ScrollPane
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 4. Back Button
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, MENU_PANEL));
        panel.add(backButton, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshRentalsTable() {
        rentalsModel.setRowCount(0); // Clear old data

        for (Rental r : rentals) {
            Car car = r.getCar();
            Customer cust = r.getCustomer();

            Object[] row = {
                    car.getCarId(),
                    car.getBrand() + " " + car.getModel(),
                    cust.getName(),
                    r.getDays(),
                    "$" + car.calculatePrice(r.getDays())
            };
            rentalsModel.addRow(row);
        }
    }

    private void saveAllData() {
        FileManager.saveCars(cars);
        FileManager.saveCustomers(customers);
        FileManager.saveUsers(users);
        FileManager.saveRentals(rentals);
    }
} // <--- FINAL CLOSING BRACE FOR THE CLASS
