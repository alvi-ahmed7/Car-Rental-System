package model;

public class Car {
    private String carId;
    private String brand;
    private String model;
    private double basePricePerDay;
    private boolean isAvailable;

    public Car(String carId, String brand, String model, double basePricePerDay) {
        this.carId = carId;
        this.brand = brand;
        this.model = model;
        this.basePricePerDay = basePricePerDay;
        this.isAvailable = true;
    }

    public String getCarId() { return carId; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public boolean isAvailable() { return isAvailable; }

    // NEW getter requested
    public double getBasePricePerDay() { return basePricePerDay; }

    public double calculatePrice(int rentalDays) {
        return basePricePerDay * rentalDays;
    }

    public void rent() { isAvailable = false; }
    public void returnCar() { isAvailable = true; }

    @Override
    public String toString() {
        return carId + "," + brand + "," + model + "," + basePricePerDay + "," + isAvailable;
    }

    public static Car fromString(String data) {
        String[] parts = data.split(",");
        Car car = new Car(parts[0], parts[1], parts[2], Double.parseDouble(parts[3]));
        if (parts.length > 4 && !Boolean.parseBoolean(parts[4])) car.rent();
        return car;
    }
}
