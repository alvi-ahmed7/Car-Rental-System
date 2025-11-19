package model;

public class Customer {
    private String customerId;
    private String name;
    private String email;

    public Customer(String customerId, String name, String email) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return customerId + "," + name + "," + email;
    }

    public static Customer fromString(String data) {
        String[] parts = data.split(",");
        return new Customer(parts[0], parts[1], parts[2]);
    }
}
