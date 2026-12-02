package ua.carrental;

import ua.carrental.model.*;
import ua.carrental.repository.GenericRepository;
import ua.carrental.exception.DuplicateIdentityException;
import ua.carrental.loader.CustomerLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.nio.file.Path;

public class Main {

    private static final Logger log =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        log.info("Application started");

        GenericRepository<Car> cars =
                new GenericRepository<>(Car.class,
                        car -> car.getLicensePlate());

        GenericRepository<Customer> customers =
                new GenericRepository<>(Customer.class,
                        customer -> customer.driverLicense());

        GenericRepository<Payment> payments =
                new GenericRepository<>(Payment.class,
                        payment -> payment.paymentId());

        System.out.println("\n1. Створення об'єктів");

        Car car = Car.of("CE1234AB", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE);

        Customer customer = new Customer(
                "DL999999", "Ivan", "Petrenko",
                LocalDate.of(1995, 5, 12));

        Branch branch = new Branch(
                "Central Branch", "Chernivtsi");

        Rental rental = new Rental(
                car, customer, branch,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 6));

        Payment payment = new Payment(
                "P001", rental, 7500,
                LocalDate.of(2026, 12, 1),
                PaymentMethod.CASH);

        cars.add(car);
        customers.add(customer);
        payments.add(payment);

        System.out.println("\n2. Пошук автомобіля");

        System.out.println(cars.findByIdentity("CE1234AB")
                .map(Object::toString)
                .orElse("Автомобіль не знайдено"));

        System.out.println(cars.findByIdentity("AA0000AA")
                .map(Object::toString)
                .orElse("Автомобіль не знайдено"));

        System.out.println("\n3. Пошук клієнта");

        System.out.println(customers.findByIdentity("DL999999")
                .map(Object::toString)
                .orElse("Клієнта не знайдено"));

        System.out.println(customers.findByIdentity("DL000000")
                .map(Object::toString)
                .orElse("Клієнта не знайдено"));

        System.out.println("\n4. Пошук платежу");

        System.out.println(payments.findByIdentity("P001")
                .map(Object::toString)
                .orElse("Платіж не знайдено"));

        System.out.println(payments.findByIdentity("P999")
                .map(Object::toString)
                .orElse("Платіж не знайдено"));

        System.out.println("\n5. Завантаження клієнтів із CSV");

        for (Customer item : CustomerLoader.load(
                Path.of("data/customers.csv"))) {

            if (!customers.addIfAbsent(item)) {
                System.out.println("Пропущено дублікат: "
                        + item.driverLicense());
            }
        }

        System.out.println("Кількість клієнтів: "
                + customers.size());

        for (Customer item : customers.findAll()) {
            System.out.println(item);
        }

        System.out.println("\n6. Перевірка дубліката через add");

        try {
            cars.add(car);
        } catch (DuplicateIdentityException e) {
            System.out.println("Помилка: автомобіль вже існує");
        }

        System.out.println("\n7. Перевірка через addIfAbsent");

        boolean added = cars.addIfAbsent(car);

        System.out.println("Об'єкт додано: " + added);
        System.out.println("Кількість автомобілів: " + cars.size());

        System.out.println("\n8. Видалення об'єктів");

        System.out.println("Видалення наявного автомобіля: "
                + cars.removeByIdentity("CE1234AB"));

        System.out.println("Видалення відсутнього автомобіля: "
                + cars.removeByIdentity("AA0000AA"));

        System.out.println("\n9. Перевірка некоректних даних");

        try {
            cars.add(null);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: некоректний об'єкт");
        }

        System.out.println("\n10. Кількість об'єктів");

        System.out.println("Автомобілі: " + cars.size());
        System.out.println("Клієнти: " + customers.size());
        System.out.println("Платежі: " + payments.size());

        log.info("Application completed successfully");

        System.out.println("\nПрограма успішно завершила роботу");
    }
}