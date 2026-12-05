package ua.carrental.model;

import ua.common.BaseEntity;
import ua.carrental.util.CarRentalUtils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.*;

import java.util.Objects;

@JsonIgnoreProperties("createdAt")
public class Car extends BaseEntity implements Comparable<Car> {

    @NotBlank(message = "Номер автомобіля не може бути порожнім")
    @Pattern(regexp = "[A-Z]{2}[0-9]{4}[A-Z]{2}",
            message = "Неправильний формат номера автомобіля")
    private final String licensePlate;

    @NotBlank(message = "Модель не може бути порожньою")
    @Size(max = 100, message = "Назва моделі надто довга")
    private final String model;

    @Min(value = 1900, message = "Рік випуску не може бути меншим за 1900")
    @Max(value = 2026, message = "Некоректний рік випуску")
    private final int year;

    @PositiveOrZero(message = "Пробіг не може бути від'ємним")
    @Max(value = 2000000, message = "Пробіг перевищує допустиме значення")
    private int mileage;

    @NotNull(message = "Статус автомобіля не вказано")
    private CarStatus status;

    @JsonCreator
    private Car(
            @JsonProperty("licensePlate") String licensePlate,
            @JsonProperty("model") String model,
            @JsonProperty("year") int year,
            @JsonProperty("mileage") int mileage,
            @JsonProperty("status") CarStatus status) {

        super();

        this.licensePlate = licensePlate == null
                ? null : licensePlate.trim().toUpperCase(java.util.Locale.ROOT);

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
        return java.util.Comparator.nullsFirst(
                java.util.Comparator.<String>naturalOrder()
        ).compare(licensePlate, other.licensePlate);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Car other)) {
            return false;
        }

        return Objects.equals(licensePlate, other.licensePlate);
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