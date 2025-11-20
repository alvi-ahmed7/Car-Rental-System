package system;

import model.Car;
import model.Customer;
import model.Rental;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String CAR_FILE = "cars.txt";
    private static final String CUSTOMER_FILE = "customers.txt";
    private static final String USER_FILE = "users.txt";
    private static final String RENTAL_FILE = "rentals.txt";

    // === CAR METHODS ===
    public static void saveCars(List<Car> cars) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CAR_FILE))) {
            for (Car car : cars) {
                pw.println(car);
            }
        } catch (IOException e) {
            System.out.println("Error saving cars: " + e.getMessage());
        }
    }

    public static List<Car> loadCars() {
        List<Car> cars = new ArrayList<>();
        File file = new File(CAR_FILE);
        if (!file.exists()) return cars;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue; // ✅ Skip empty lines safely
                cars.add(Car.fromString(line));
            }
        } catch (IOException e) {
            System.out.println("Error loading cars: " + e.getMessage());
        }
        return cars;
    }


    // === CUSTOMER METHODS ===
    public static void saveCustomers(List<Customer> customers) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CUSTOMER_FILE))) {
            for (Customer c : customers) pw.println(c);
        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }

    public static List<Customer> loadCustomers() {
        List<Customer> list = new ArrayList<>();
        File file = new File(CUSTOMER_FILE);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                list.add(Customer.fromString(line));
            }
        } catch (IOException e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
        return list;
    }

    // === USER METHODS ===
    public static void saveUsers(List<User> users) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USER_FILE))) {
            for (User u : users) pw.println(u);
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USER_FILE);
        if (!file.exists()) return users;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) users.add(User.fromString(line));
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    // === RENTAL METHODS ===
    public static void saveRentals(List<Rental> rentals) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RENTAL_FILE))) {
            for (Rental r : rentals) {
                pw.println(r.getCar().getCarId() + "," + r.getCustomer().getCustomerId() + "," + r.getDays());
            }
        } catch (IOException e) {
            System.out.println("Error saving rentals: " + e.getMessage());
        }
    }

    public static List<Rental> loadRentals(List<Car> cars, List<Customer> customers) {
        List<Rental> rentals = new ArrayList<>();
        File file = new File(RENTAL_FILE);
        if (!file.exists()) return rentals;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String carId = parts[0];
                    String custId = parts[1];
                    int days = Integer.parseInt(parts[2]);

                    Car car = cars.stream()
                            .filter(c -> c.getCarId().equals(carId))
                            .findFirst().orElse(null);

                    Customer cust = customers.stream()
                            .filter(c -> c.getCustomerId().equals(custId))
                            .findFirst().orElse(null);

                    if (car != null && cust != null) {
                        car.rent(); // mark as unavailable
                        rentals.add(new Rental(car, cust, days));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading rentals: " + e.getMessage());
        }

        return rentals;
    }
}
