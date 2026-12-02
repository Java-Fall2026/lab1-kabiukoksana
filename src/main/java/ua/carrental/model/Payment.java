package ua.carrental.model;

import ua.carrental.util.CarRentalUtils;
import java.time.LocalDate;

public record Payment(
        String paymentId,
        Rental rental,
        double amount,
        LocalDate paymentDate,
        PaymentMethod paymentMethod
) {
    public Payment {
        paymentId = CarRentalUtils.requireNotBlank(
                paymentId, "Payment ID");

        rental = CarRentalUtils.requireNotNull(
                rental, "Rental");

        amount = CarRentalUtils.requirePositive(
                amount, "Amount");

        paymentDate = CarRentalUtils.validatePaymentDate(
                paymentDate, rental.startDate());

        paymentMethod = CarRentalUtils.requireNotNull(
                paymentMethod, "Payment method");
    }
}