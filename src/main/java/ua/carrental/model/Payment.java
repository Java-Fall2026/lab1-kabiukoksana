package ua.carrental.model;

import ua.carrental.util.CarRentalUtils;

import java.time.LocalDate;
import java.util.Comparator;

public record Payment(
        String paymentId,
        Rental rental,
        double amount,
        LocalDate paymentDate,
        PaymentMethod paymentMethod
) implements Comparable<Payment> {

    public Payment {
        CarRentalUtils.requireNotBlank(paymentId, "Payment ID");
        CarRentalUtils.requireNotNull(rental, "Rental");
        CarRentalUtils.requirePositive(amount, "Amount");
        CarRentalUtils.validatePaymentDate(
                paymentDate, rental.startDate());
        CarRentalUtils.requireNotNull(paymentMethod, "Payment method");
    }

    @Override
    public int compareTo(Payment other) {
        return Comparator.comparingDouble(Payment::amount)
                .thenComparing(Payment::paymentId)
                .thenComparing(Payment::paymentDate)
                .thenComparing(Payment::paymentMethod)
                .thenComparing(p -> p.rental().car())
                .thenComparing(p -> p.rental().customer().driverLicense())
                .thenComparing(p -> p.rental().customer().firstName())
                .thenComparing(p -> p.rental().customer().lastName())
                .thenComparing(p -> p.rental().customer().birthDate())
                .thenComparing(p -> p.rental().branch().name())
                .thenComparing(p -> p.rental().branch().location())
                .thenComparing(p -> p.rental().startDate())
                .thenComparing(p -> p.rental().endDate())
                .compare(this, other);
    }
}