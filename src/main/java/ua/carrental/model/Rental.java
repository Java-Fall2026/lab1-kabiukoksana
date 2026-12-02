package ua.carrental.model;

import ua.carrental.util.CarRentalUtils;
import ua.carrental.validation.ValidRentalDates;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@ValidRentalDates
public record Rental(

        @NotNull(message = "Автомобіль не вказано")
        @Valid
        Car car,

        @NotNull(message = "Клієнта не вказано")
        @Valid
        Customer customer,

        @NotNull(message = "Відділення не вказано")
        @Valid
        Branch branch,

        @NotNull(message = "Дату початку оренди не вказано")
        LocalDate startDate,

        @NotNull(message = "Дату завершення оренди не вказано")
        LocalDate endDate

) {

    public long rentalDays() {
        return CarRentalUtils.rentalDays(this);
    }
}