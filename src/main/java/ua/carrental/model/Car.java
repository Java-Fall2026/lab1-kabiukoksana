package ua.carrental.model;

import ua.common.BaseEntity;
import ua.carrental.util.CarRentalUtils;
import java.util.Objects;

public class Car extends BaseEntity {

    private final String licensePlate;
    private final String model;
    private final int year;
    private int mileage;
    private CarStatus status;

    private Car(String licensePlate, String model, int year,
                int mileage, CarStatus status) {
        super();

        this.licensePlate =
                CarRentalUtils.normalizeLicensePlate(licensePlate);
        this.model =
                CarRentalUtils.requireNotBlank(model, "Model");
        this.year = CarRentalUtils.validateYear(year);

        setMileage(mileage);
        setStatus(status);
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

    public final void setMileage(int mileage) {
        this.mileage = CarRentalUtils.validateMileage(mileage);
    }

    public final void setStatus(CarStatus status) {
        this.status = CarRentalUtils.requireNotNull(status, "Status");
    }

    public int carAgeYears() {
        return CarRentalUtils.carAgeYears(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Car other = (Car) obj;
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
                ", createdAt=" + createdAt +
                '}';
    }
}