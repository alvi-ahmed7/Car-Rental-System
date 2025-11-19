package system;

import model.*;
import java.util.*;

public class CarRentalSystem {
    private List<Car> cars;
    private List<Customer> customers;
    private List<Rental> rentals;
    private List<User> users;
    private Scanner scanner = new Scanner(System.in);

    public CarRentalSystem() {
        cars = FileManager.loadCars();
        customers = FileManager.loadCustomers();
        users = FileManager.loadUsers();
        rentals = FileManager.loadRentals(cars, customers);

        if (cars.isEmpty()) {
            cars.add(new Car("C001", "Toyota", "Camry", 60.0));
            cars.add(new Car("C002", "Honda", "Accord", 70.0));
            cars.add(new Car("C003", "Toyota", "Mark", 150.0));
            cars.add(new Car("C004", "Toyota", "Supra", 300.0));
            cars.add(new Car("C005", "Nissan", "GTR", 310.0));
        }
    }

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
                    case 1 -> register();
                    case 2 -> login();
                    case 3 -> {
                        System.out.println("Exiting...");
                        FileManager.saveCars(cars);
                        FileManager.saveCustomers(customers);
                        FileManager.saveUsers(users);
                        FileManager.saveRentals(rentals);
                        return;
                    }
                    default -> System.out.println("Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private void register() {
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

    private void login() {
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        for (User u : users) {
            if (u.getEmail().equals(email) && u.getPassword().equals(password)) {
                System.out.println("Login successful! Welcome, " + email);
                menu();
                return;
            }
        }
        System.out.println("Invalid credentials.");
    }

    private void menu() {
        while (true) {
            System.out.println("\n===== Main Menu =====");
            System.out.println("1. Rent a Car");
            System.out.println("2. Return a Car");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> rentCar();
                    case 2 -> returnCar();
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

    private void rentCar() {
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
            System.out.println("Car rented successfully!");
        }
    }

    private void returnCar() {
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
}
