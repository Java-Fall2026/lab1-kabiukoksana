package ua.carrental.model;

import ua.carrental.util.CarRentalUtils;

import java.time.LocalDate;

public record Customer(
        String driverLicense,
        String firstName,
        String lastName,
        LocalDate birthDate
) {
    public Customer {
        driverLicense = CarRentalUtils.requireNotBlank(
                driverLicense, "Driver license");

        firstName = CarRentalUtils.requireNotBlank(
                firstName, "First name");

        lastName = CarRentalUtils.requireNotBlank(
                lastName, "Last name");

        birthDate = CarRentalUtils.validateBirthDate(birthDate);
    }
}