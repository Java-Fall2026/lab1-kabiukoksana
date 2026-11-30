package ua.carrental.model;

import ua.common.BaseEntity;
import ua.carrental.util.CarRentalUtils;
import java.time.LocalDate;
import java.util.Objects;

public class Customer extends BaseEntity {

    private final String driverLicense;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDate;

    private Customer(String driverLicense, String firstName,
                     String lastName, LocalDate birthDate) {
        super();

        this.driverLicense = CarRentalUtils.requireNotBlank(
                driverLicense, "Driver license");

        this.firstName = CarRentalUtils.requireNotBlank(
                firstName, "First name");

        this.lastName = CarRentalUtils.requireNotBlank(
                lastName, "Last name");

        this.birthDate =
                CarRentalUtils.validateBirthDate(birthDate);
    }

    public static Customer of(String driverLicense,
                              String firstName,
                              String lastName,
                              LocalDate birthDate) {
        return new Customer(
                driverLicense, firstName, lastName, birthDate);
    }

    public String getDriverLicense() {
        return driverLicense;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Customer other = (Customer) obj;
        return driverLicense.equals(other.driverLicense);
    }

    @Override
    public int hashCode() {
        return Objects.hash(driverLicense);
    }

    @Override
    public String toString() {
        return "Customer{" +
                "driverLicense='" + driverLicense + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", birthDate=" + birthDate +
                ", createdAt=" + createdAt +
                '}';
    }
}