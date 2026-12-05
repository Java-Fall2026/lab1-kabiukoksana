package ua.carrental.model;

import ua.carrental.validation.ValidPaymentDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Comparator;

@ValidPaymentDate
public record Payment(

        @NotBlank(message = "Номер платежу не може бути порожнім")
        @Pattern(regexp = "P[0-9]{3,}",
                message = "Неправильний формат номера платежу")
        String paymentId,

        @NotNull(message = "Оренду не вказано")
        @Valid
        Rental rental,

        @Positive(message = "Сума платежу повинна бути додатною")
        double amount,

        @NotNull(message = "Дату платежу не вказано")
        LocalDate paymentDate,

        @NotNull(message = "Спосіб оплати не вказано")
        PaymentMethod paymentMethod

) implements Comparable<Payment> {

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