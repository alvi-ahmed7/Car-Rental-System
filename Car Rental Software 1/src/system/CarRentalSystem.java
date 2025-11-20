package system;

import model.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CarRentalSystem - console + GUI friendly version
 * - Keeps original console methods (private)
 * - Adds public GUI-friendly helper methods (login/register/rent/return/getCars/saveAllData)
 * - Uses FileManager for persistence
 */
public class CarRentalSystem {
    private List<Car> cars;
    private List<Customer> customers;
    private List<Rental> rentals;
    private List<User> users;
    private Scanner scanner = new Scanner(System.in);

    public CarRentalSystem() {
        // Load saved data (if files exist)
        cars = FileManager.loadCars();
        customers = FileManager.loadCustomers();
        users = FileManager.loadUsers();
        rentals = FileManager.loadRentals(cars, customers);

        // If no cars defined in file, create default cars
        if (cars.isEmpty()) {
            cars.add(new Car("C001", "Toyota", "Camry", 60.0));
            cars.add(new Car("C002", "Honda", "Accord", 70.0));
            cars.add(new Car("C003", "Toyota", "Mark", 150.0));
            cars.add(new Car("C004", "Toyota", "Supra", 300.0));
            cars.add(new Car("C005", "Nissan", "GTR", 310.0));
            FileManager.saveCars(cars); // persist defaults
        }
    }

    // ------------------------
    // Console-mode entrypoint
    // ------------------------
    public void start() {
        System.out.println("===== Car Rental System =====");
        while (true) {
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> registerConsole();
                    case 2 -> loginConsole();
                    case 3 -> {
                        System.out.println("Exiting...");
                        saveAllData();
                        return;
                    }
                    default -> System.out.println("Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // ------------------------
    // Console-only methods (keep private)
    // ------------------------
    private void registerConsole() {
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        if (!User.isValidEmail(email)) {
            System.out.println("Invalid email format!");
            return;
        }
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        users.add(new User(email, password));
        FileManager.saveUsers(users);
        System.out.println("Registration successful!");
    }

    private void loginConsole() {
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        for (User u : users) {
            if (u.getEmail().equals(email) && u.getPassword().equals(password)) {
                System.out.println("Login successful! Welcome, " + email);
                menuConsole();
                return;
            }
        }
        System.out.println("Invalid credentials.");
    }

    private void menuConsole() {
        while (true) {
            System.out.println("\n===== Main Menu =====");
            System.out.println("1. Rent a Car");
            System.out.println("2. Return a Car");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> rentCarConsole();
                    case 2 -> returnCarConsole();
                    case 3 -> {
                        FileManager.saveCars(cars);
                        FileManager.saveCustomers(customers);
                        FileManager.saveRentals(rentals);
                        return;
                    }
                    default -> System.out.println("Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input, please enter a number.");
            }
        }
    }

    private void rentCarConsole() {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter your email: ");
        String email = scanner.nextLine();

        Customer customer = new Customer("CUS" + (customers.size() + 1), name, email);
        customers.add(customer);

        System.out.println("\nAvailable Cars:");
        for (Car c : cars) {
            if (c.isAvailable()) System.out.println(c.getCarId() + " - " + c.getBrand() + " " + c.getModel());
        }

        System.out.print("Enter car ID: ");
        String id = scanner.nextLine();

        Car selected = cars.stream()
                .filter(c -> c.getCarId().equals(id) && c.isAvailable())
                .findFirst()
                .orElse(null);

        if (selected == null) {
            System.out.println("Car not found or not available.");
            return;
        }

        System.out.print("Enter rental days: ");
        int days = Integer.parseInt(scanner.nextLine());
        double total = selected.calculatePrice(days);
        System.out.printf("Total Price: $%.2f%n", total);

        System.out.print("Confirm rental (Y/N): ");
        if (scanner.nextLine().equalsIgnoreCase("Y")) {
            selected.rent();
            rentals.add(new Rental(selected, customer, days));
            FileManager.saveRentals(rentals);
            FileManager.saveCars(cars);
            FileManager.saveCustomers(customers);
            System.out.println("Car rented successfully!");
        }
    }

    private void returnCarConsole() {
        System.out.print("Enter car ID to return: ");
        String id = scanner.nextLine();

        for (Rental r : new ArrayList<>(rentals)) {
            if (r.getCar().getCarId().equals(id)) {
                r.getCar().returnCar();
                rentals.remove(r);
                FileManager.saveRentals(rentals);
                FileManager.saveCars(cars);
                System.out.println("Car returned successfully!");
                return;
            }
        }
        System.out.println("Rental record not found.");
    }

    // ------------------------
    // Public GUI-friendly methods
    // ------------------------

    /**
     * Return reference to cars list for GUI read-only displays (do not modify returned list directly)
     */
    public List<Car> getCars() {
        return Collections.unmodifiableList(cars);
    }

    /**
     * GUI-friendly login (returns true on success)
     */
    public boolean login(String email, String password) {
        for (User u : users) {
            if (u.getEmail().equals(email) && u.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }

    /**
     * GUI-friendly register (returns true if created, false if invalid or exists)
     */
    public boolean register(String email, String password) {
        if (!User.isValidEmail(email)) return false;
        for (User u : users) if (u.getEmail().equals(email)) return false;
        users.add(new User(email, password));
        FileManager.saveUsers(users);
        return true;
    }

    /**
     * GUI-friendly rent method (creates a customer, marks car rented and persists)
     */
    public boolean rentCarGUI(String customerName, String customerEmail, String carId, int days) {
        Car selected = cars.stream()
                .filter(c -> c.getCarId().equals(carId) && c.isAvailable())
                .findFirst()
                .orElse(null);
        if (selected == null) return false;

        Customer cust = new Customer("CUS" + (customers.size() + 1), customerName, customerEmail);
        customers.add(cust);

        selected.rent();
        rentals.add(new Rental(selected, cust, days));

        // persist changes
        FileManager.saveRentals(rentals);
        FileManager.saveCars(cars);
        FileManager.saveCustomers(customers);
        return true;
    }

    /**
     * GUI-friendly return method (returns true if successful)
     */
    public boolean returnCarGUI(String carId) {
        for (Rental r : new ArrayList<>(rentals)) {
            if (r.getCar().getCarId().equals(carId)) {
                r.getCar().returnCar();
                rentals.remove(r);
                FileManager.saveRentals(rentals);
                FileManager.saveCars(cars);
                return true;
            }
        }
        return false;
    }

    /**
     * Save everything to files
     */
    public void saveAllData() {
        FileManager.saveCars(cars);
        FileManager.saveCustomers(customers);
        FileManager.saveUsers(users);
        FileManager.saveRentals(rentals);
    }

    // ------------------------
    // Optional helpers (search, view rentals etc.)
    // ------------------------

    /**
     * Find a car by ID (returns null if not found)
     */
    public Car findCarById(String carId) {
        return cars.stream().filter(c -> c.getCarId().equals(carId)).findFirst().orElse(null);
    }

    /**
     * Returns current rentals as read-only list for GUI
     */
    public List<Rental> getRentals() {
        return Collections.unmodifiableList(rentals);
    }

    /**
     * Return customers list (read-only)
     */
    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }
}
