package ua.carrental.util;

import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import ua.carrental.model.Car;
import ua.carrental.model.Rental;
import ua.carrental.model.CarStatus;
import ua.carrental.model.PaymentMethod;

public class CarRentalUtils {

    static final int MIN_YEAR = 1900;
    static final int MAX_MILEAGE = 2000000;
    static final int MIN_AGE = 18;

    private CarRentalUtils() {
    }

    public static <T> T requireNotNull(T value, String fieldName) {
        return ValidationHelper.requireNotNull(value, fieldName);
    }

    public static String requireNotBlank(String value, String fieldName) {
        return ValidationHelper.requireNotBlank(value, fieldName);
    }

    public static double requirePositive(double value, String fieldName) {
        return ValidationHelper.requirePositive(value, fieldName);
    }

    public static String normalizeLicensePlate(String value) {
        return FormatHelper.normalize(
                requireNotBlank(value, "License plate"));
    }

    public static String capitalize(String value) {
        return FormatHelper.capitalize(requireNotBlank(value, "Text"));
    }

    public static String formatMoney(double value) {
        return FormatHelper.formatMoney(value);
    }

    public static int validateYear(int year) {
        return ValidationHelper.requireInRange(
                year, MIN_YEAR, Year.now().getValue(), "Year");
    }

    public static int validateMileage(int mileage) {
        return ValidationHelper.requireInRange(
                mileage, 0, MAX_MILEAGE, "Mileage");
    }

    public static LocalDate validateBirthDate(LocalDate date) {
        requireNotNull(date, "Birth date");

        if (date.isAfter(LocalDate.now().minusYears(MIN_AGE))) {
            throw new IllegalArgumentException(
                    "Customer must be at least 18 years old, got: " + date);
        }

        return date;
    }

    public static LocalDate validateEndDate(LocalDate end,
                                            LocalDate start) {
        requireNotNull(end, "End date");
        requireNotNull(start, "Start date");

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "End date must not be before " + start +
                            ", got: " + end);
        }

        return end;
    }

    public static LocalDate validatePaymentDate(LocalDate date,
                                                LocalDate start) {
        requireNotNull(date, "Payment date");
        requireNotNull(start, "Start date");

        if (date.isBefore(start)) {
            throw new IllegalArgumentException(
                    "Payment date must not be before " + start +
                            ", got: " + date);
        }

        return date;
    }

    public static long rentalDays(Rental rental) {
        requireNotNull(rental, "Rental");

        return ChronoUnit.DAYS.between(
                rental.startDate(), rental.endDate());
    }

    public static int carAgeYears(Car car) {
        requireNotNull(car, "Car");

        return Year.now().getValue() - car.getYear();
    }

    public static String statusDescription(CarStatus status) {
        requireNotNull(status, "Status");

        return switch (status) {
            case AVAILABLE -> "Доступний";
            case RENTED -> "Орендований";
            case MAINTENANCE -> "На обслуговуванні";
            case RESERVED -> "Зарезервований";
        };
    }

    public static boolean isElectronicPayment(PaymentMethod method) {
        requireNotNull(method, "Payment method");

        return switch (method) {
            case CREDIT_CARD, DEBIT_CARD, ONLINE -> true;
            case CASH -> false;
        };
    }
}