package ua.carrental.model;

import ua.common.BaseEntity;
import ua.carrental.util.CarRentalUtils;
import java.time.LocalDate;
import java.util.Objects;

public class Rental extends BaseEntity {

    private final Car car;
    private final Customer customer;
    private final Branch branch;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Rental(Car car, Customer customer, Branch branch,
                  LocalDate startDate, LocalDate endDate) {
        super();

        this.car = CarRentalUtils.requireNotNull(car, "Car");
        this.customer = CarRentalUtils.requireNotNull(
                customer, "Customer");
        this.branch = CarRentalUtils.requireNotNull(branch, "Branch");

        this.startDate = CarRentalUtils.requireNotNull(
                startDate, "Start date");

        this.endDate = CarRentalUtils.validateEndDate(
                endDate, this.startDate);
    }

    public Car getCar() {
        return car;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Branch getBranch() {
        return branch;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public long rentalDays() {
        return CarRentalUtils.rentalDays(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Rental other = (Rental) obj;

        return car.equals(other.car) &&
                customer.equals(other.customer) &&
                branch.equals(other.branch) &&
                startDate.equals(other.startDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(car, customer, branch, startDate);
    }

    @Override
    public String toString() {
        return "Rental{" +
                "car=" + car +
                ", customer=" + customer +
                ", branch=" + branch +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", createdAt=" + createdAt +
                '}';
    }
}