package ua.carrental;

import ua.carrental.model.*;
import ua.carrental.util.CarRentalUtils;
import java.time.LocalDate;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        System.out.println("Лабораторна робота №2");
        System.out.println("Варіант 19. Оренда автомобілів");

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(5);

        System.out.println("\n1. Створення об'єктів");

        Car car = Car.of(
                "  ce1234ab  ", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE);

        Customer customer = new Customer(
                "DL-1001", "Ivan", "Petrenko",
                LocalDate.of(1998, 5, 12));

        Branch branch = new Branch(
                "Central", "Chernivtsi");

        Rental rental = new Rental(
                car, customer, branch, start, end);

        Payment payment = new Payment(
                "PAY-1001", rental, 7500,
                start, PaymentMethod.CREDIT_CARD);

        System.out.println("\n2. Робота з компонентами record");

        System.out.println("Посвідчення водія: " + customer.driverLicense());
        System.out.println("Ім'я: " + customer.firstName());
        System.out.println("Прізвище: " + customer.lastName());
        System.out.println("Дата народження: " + customer.birthDate());

        System.out.println("Назва філії: " + branch.name());
        System.out.println("Місце розташування: " + branch.location());

        System.out.println("Початок оренди: " + rental.startDate());
        System.out.println("Кінець оренди: " + rental.endDate());

        System.out.println("Номер платежу: " + payment.paymentId());
        System.out.println("Сума платежу: " + payment.amount());
        System.out.println("Метод оплати: " + payment.paymentMethod());

        System.out.println("\n3. Робота з enum");

        System.out.println("Усі статуси автомобіля:");

        for (CarStatus status : CarStatus.values()) {
            System.out.println(status + ", доступний: " +
                    status.isAvailable());
        }

        System.out.println("\nУсі способи оплати:");

        for (PaymentMethod method : PaymentMethod.values()) {
            System.out.println(method);
        }

        System.out.println("\nПоточний статус: " + car.getStatus());
        System.out.println("Автомобіль доступний: " +
                car.getStatus().isAvailable());

        try {
            CarStatus.valueOf("UNKNOWN");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка enum: " + e.getMessage());
        }

        System.out.println("\n4. Робота switch-виразів");

        System.out.println("Статус автомобіля: " +
                CarRentalUtils.statusDescription(car.getStatus()));

        System.out.println("Електронна оплата: " +
                CarRentalUtils.isElectronicPayment(payment.paymentMethod()));

        System.out.println("Оплата готівкою є електронною: " +
                CarRentalUtils.isElectronicPayment(PaymentMethod.CASH));

        System.out.println("\n5. Перевірка валідації");

        try {
            Car.of("CE5678AB", "BMW",
                    1800, 50000, CarStatus.AVAILABLE);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        try {
            new Customer("DL-1002", "Anna", "Koval",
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

        try {
            new Payment("PAY-1002", rental, -500,
                    start, PaymentMethod.CASH);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        System.out.println("\n6. Робота сеттерів");

        car.setMileage(66000);
        car.setStatus(CarStatus.RENTED);

        System.out.println("Новий пробіг: " + car.getMileage());
        System.out.println("Новий статус: " + car.getStatus());
        System.out.println("Автомобіль доступний: " +
                car.getStatus().isAvailable());

        try {
            car.setMileage(-100);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        System.out.println("Пробіг після помилки: " + car.getMileage());

        System.out.println("\n7. Порівняння об'єктів record");

        Customer customer2 = new Customer(
                "DL-1001", "Ivan", "Petrenko",
                LocalDate.of(1998, 5, 12));

        Customer customer3 = new Customer(
                "DL-1003", "Anna", "Koval",
                LocalDate.of(2000, 3, 15));

        System.out.println("customer == customer2: " +
                (customer == customer2));

        System.out.println("customer.equals(customer2): " +
                customer.equals(customer2));

        System.out.println("hashCode customer: " +
                customer.hashCode());

        System.out.println("hashCode customer2: " +
                customer2.hashCode());

        System.out.println("Однакові hashCode: " +
                (customer.hashCode() == customer2.hashCode()));

        System.out.println("customer.equals(customer3): " +
                customer.equals(customer3));

        System.out.println("\n8. Обчислювані методи");

        System.out.println("Тривалість оренди: " +
                rental.rentalDays() + " днів");

        System.out.println("Вік автомобіля: " +
                car.carAgeYears() + " років");

        System.out.println("Сума оплати: " +
                CarRentalUtils.formatMoney(payment.amount()) + " грн");

        System.out.println("Дата створення автомобіля: " +
                car.getCreatedAt());

        System.out.println("\n9. Робота toString()");

        System.out.println(car);
        System.out.println(customer);
        System.out.println(branch);
        System.out.println(rental);
        System.out.println(payment);
    }
}