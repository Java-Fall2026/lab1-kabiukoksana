package ua.carrental;

import ua.carrental.model.*;
import ua.carrental.util.CarRentalUtils;
import java.time.LocalDate;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.out.println("Лабораторна робота №1");
        System.out.println("Варіант 19. Оренда автомобілів");

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(5);

        System.out.println("\n1. Створення об'єктів");

        Car car = Car.of(
                "  ce1234ab  ", "Toyota Corolla",
                2020, 65000, " available ");

        Customer customer = Customer.of(
                "DL-1001", "Ivan", "Petrenko",
                LocalDate.of(1998, 5, 12));

        Branch branch = new Branch(
                "Central", "Chernivtsi");

        Rental rental = new Rental(
                car, customer, branch, start, end);

        Payment payment = new Payment(
                "PAY-1001", rental, 7500,
                start, " credit_card ");

        System.out.println("\n2. Нормалізація даних");

        System.out.println("Початковий номер: '  ce1234ab  '");
        System.out.println("Нормалізований номер: " +
                car.getLicensePlate());

        System.out.println("Статус: " + car.getStatus());
        System.out.println("Метод оплати: " +
                payment.getPaymentMethod());

        System.out.println("\n3. Перевірка валідації");

        try {
            Car.of("CE5678AB", "BMW",
                    1800, 50000, "AVAILABLE");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        try {
            Customer.of("DL-1002", "Anna", "Koval",
                    LocalDate.now().minusYears(15));
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        try {
            new Rental(car, customer, branch,
                    start, start.minusDays(1));
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        System.out.println("\n4. Робота сеттерів");

        car.setMileage(66000);
        car.setStatus(" rented ");

        System.out.println("Новий пробіг: " + car.getMileage());
        System.out.println("Новий статус: " + car.getStatus());

        try {
            car.setMileage(-100);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        try {
            car.setStatus("UNKNOWN");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        System.out.println("Пробіг після помилки: " +
                car.getMileage());

        System.out.println("Статус після помилки: " +
                car.getStatus());

        System.out.println("\n5. Порівняння об'єктів");

        Car car2 = Car.of(
                "CE1234AB", "Toyota Corolla",
                2020, 66000, "RENTED");

        Car car3 = Car.of(
                "CE9999AB", "Audi A4",
                2022, 30000, "AVAILABLE");

        System.out.println("car == car2: " + (car == car2));
        System.out.println("car.equals(car2): " + car.equals(car2));

        System.out.println("hashCode car: " + car.hashCode());
        System.out.println("hashCode car2: " + car2.hashCode());

        System.out.println("Однакові hashCode: " +
                (car.hashCode() == car2.hashCode()));

        System.out.println("car.equals(car3): " + car.equals(car3));

        Rental rental2 = new Rental(
                car2, customer, branch, start, end);

        System.out.println("rental.equals(rental2): " +
                rental.equals(rental2));

        System.out.println("\n6. Обчислювані методи");

        System.out.println("Тривалість оренди: " +
                rental.rentalDays() + " днів");

        System.out.println("Вік автомобіля: " +
                car.carAgeYears() + " років");

        System.out.println("Сума оплати: " +
                CarRentalUtils.formatMoney(payment.getAmount()) + " грн");

        System.out.println("\n7. Модифікатори доступу");

        System.out.println("Дата створення: " + car.getCreatedAt());

        // ValidationHelper is package-private.
        // ua.carrental.util.ValidationHelper.requirePositive(10, "Amount");

        // Car constructor is private.
        // Car test = new Car("CE1234AB", "Toyota", 2020, 0, "AVAILABLE");

        // The protected field cannot be accessed directly from Main.
        // System.out.println(car.createdAt);

        System.out.println("\n8. Інформація про всі сутності");

        System.out.println(car);
        System.out.println(customer);
        System.out.println(branch);
        System.out.println(rental);
        System.out.println(payment);
    }
}