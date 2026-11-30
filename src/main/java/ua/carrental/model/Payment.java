package ua.carrental.model;

import ua.common.BaseEntity;
import ua.carrental.util.CarRentalUtils;
import java.time.LocalDate;
import java.util.Objects;

public class Payment extends BaseEntity {

    private final String paymentId;
    private final Rental rental;
    private final double amount;
    private final LocalDate paymentDate;
    private final String paymentMethod;

    public Payment(String paymentId, Rental rental,
                   double amount, LocalDate paymentDate,
                   String paymentMethod) {
        super();

        this.paymentId = CarRentalUtils.requireNotBlank(
                paymentId, "Payment ID");

        this.rental = CarRentalUtils.requireNotNull(
                rental, "Rental");

        this.amount = CarRentalUtils.requirePositive(
                amount, "Amount");

        this.paymentDate = CarRentalUtils.validatePaymentDate(
                paymentDate, rental.getStartDate());

        this.paymentMethod =
                CarRentalUtils.validatePaymentMethod(paymentMethod);
    }

    public String getPaymentId() {
        return paymentId;
    }

    public Rental getRental() {
        return rental;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Payment other = (Payment) obj;
        return paymentId.equals(other.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId='" + paymentId + '\'' +
                ", rental=" + rental +
                ", amount=" + CarRentalUtils.formatMoney(amount) +
                ", paymentDate=" + paymentDate +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}