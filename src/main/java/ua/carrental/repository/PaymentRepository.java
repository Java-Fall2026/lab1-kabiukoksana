package ua.carrental.repository;

import ua.carrental.model.Payment;
import ua.carrental.model.PaymentMethod;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class PaymentRepository extends GenericRepository<Payment> {

    private static final Logger logger =
            LoggerFactory.getLogger(PaymentRepository.class);

    public PaymentRepository() {
        super(Payment.class, Payment::paymentId);
    }

    public List<Payment> sortByAmount() {
        return findAllSorted(
                (a, b) -> Double.compare(a.amount(), b.amount()),
                "amount"
        );
    }

    public List<Payment> sortByDateAndAmount() {
        return findAllSorted(
                Comparator.comparing(Payment::paymentDate)
                        .reversed()
                        .thenComparingDouble(Payment::amount),
                "date DESC and amount ASC"
        );
    }

    public List<Payment> findByCustomerName(String name) {
        List<Payment> result = stream()
                .filter(payment -> payment.rental().customer()
                        .firstName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .toList();

        logSearch("customer name " + name, result.size());

        return result;
    }

    public List<Payment> findByAmountRange(double min, double max) {
        List<Payment> result = stream()
                .filter(payment -> payment.amount() >= min
                        && payment.amount() <= max)
                .toList();

        logSearch("amount range " + min + "-" + max, result.size());

        return result;
    }

    public List<Payment> findByMethodAndAmount(
            PaymentMethod method, double minAmount) {

        List<Payment> result = stream()
                .filter(payment -> payment.paymentMethod() == method)
                .filter(payment -> payment.amount() >= minAmount)
                .toList();

        logSearch("method " + method + ", amount >= " + minAmount,
                result.size());

        return result;
    }

    public Optional<Payment> findFirstByMethod(PaymentMethod method) {
        Optional<Payment> result = stream()
                .filter(payment -> payment.paymentMethod() == method)
                .findFirst();

        logSearch("first payment by " + method,
                result.isEmpty() ? 0 : 1);

        return result;
    }

    public Map<PaymentMethod, List<Payment>> groupByMethod() {
        Map<PaymentMethod, List<Payment>> result = stream()
                .collect(Collectors.groupingBy(Payment::paymentMethod));

        logger.info("Grouped payments by method: {} groups",
                result.size());

        return result;
    }

    public double totalAmount() {
        double result = stream()
                .mapToDouble(Payment::amount)
                .sum();

        logger.info("Total payment amount: {}", result);

        return result;
    }

    private void logSearch(String criterion, int count) {
        if (count == 0) {
            logger.warn("Search by {}: no payments found", criterion);
        } else {
            logger.info("Search by {}: {} payments found",
                    criterion, count);
        }
    }
}