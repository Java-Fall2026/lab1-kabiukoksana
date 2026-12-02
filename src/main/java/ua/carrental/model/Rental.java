package ua.carrental.model;

import ua.carrental.util.CarRentalUtils;
import java.time.LocalDate;

public record Rental(
        Car car,
        Customer customer,
        Branch branch,
        LocalDate startDate,
        LocalDate endDate
) {
    public Rental {
        car = CarRentalUtils.requireNotNull(car, "Car");
        customer = CarRentalUtils.requireNotNull(customer, "Customer");
        branch = CarRentalUtils.requireNotNull(branch, "Branch");

        startDate = CarRentalUtils.requireNotNull(
                startDate, "Start date");

        endDate = CarRentalUtils.validateEndDate(
                endDate, startDate);
    }

    public long rentalDays() {
        return CarRentalUtils.rentalDays(this);
    }
}