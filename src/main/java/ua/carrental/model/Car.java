package ua.carrental.model;

import ua.common.BaseEntity;
import ua.carrental.util.CarRentalUtils;

import java.util.Objects;

public class Car extends BaseEntity implements Comparable<Car> {

    private final String licensePlate;
    private final String model;
    private final int year;
    private int mileage;
    private CarStatus status;

    private Car(String licensePlate, String model, int year,
                int mileage, CarStatus status) {

        super();

        CarRentalUtils.requireNotBlank(licensePlate, "License plate");
        CarRentalUtils.requireNotBlank(model, "Model");
        CarRentalUtils.validateYear(year);
        CarRentalUtils.validateMileage(mileage);
        CarRentalUtils.requireNotNull(status, "Status");

        this.licensePlate =
                CarRentalUtils.normalizeLicensePlate(licensePlate);

        this.model = model;
        this.year = year;
        this.mileage = mileage;
        this.status = status;
    }

    public static Car of(String licensePlate, String model,
                         int year, int mileage, CarStatus status) {

        return new Car(licensePlate, model, year, mileage, status);
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public int getMileage() {
        return mileage;
    }

    public CarStatus getStatus() {
        return status;
    }

    public void setMileage(int mileage) {
        CarRentalUtils.validateMileage(mileage);
        this.mileage = mileage;
    }

    public void setStatus(CarStatus status) {
        CarRentalUtils.requireNotNull(status, "Status");
        this.status = status;
    }

    @Override
    public int compareTo(Car other) {
        return licensePlate.compareTo(other.licensePlate);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Car other)) {
            return false;
        }

        return licensePlate.equals(other.licensePlate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(licensePlate);
    }

    @Override
    public String toString() {
        return "Car{" +
                "licensePlate='" + licensePlate + '\'' +
                ", model='" + model + '\'' +
                ", year=" + year +
                ", mileage=" + mileage +
                ", status=" + status +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}