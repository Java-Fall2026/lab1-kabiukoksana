package ua.carrental;

import ua.carrental.model.*;
import ua.carrental.loader.CustomerLoader;
import ua.carrental.loader.BranchLoader;
import ua.carrental.exception.InvalidDataException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final Logger log =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        log.info("Application started");

        System.out.println("\n1. Читання даних клієнтів");

        List<Customer> customers =
                CustomerLoader.load(Path.of("data/customers.csv"));

        for (Customer customer : customers) {
            System.out.println(customer);
        }

        System.out.println("Кількість клієнтів: " + customers.size());

        System.out.println("\n2. Читання даних філій");

        List<Branch> branches =
                BranchLoader.load(Path.of("data/branches.csv"));

        for (Branch branch : branches) {
            System.out.println(branch);
        }

        System.out.println("Кількість філій: " + branches.size());

        System.out.println("\n3. Читання відсутнього файлу");

        List<Customer> missing =
                CustomerLoader.load(Path.of("data/missing.csv"));

        System.out.println("Кількість отриманих записів: " + missing.size());
        System.out.println("Програма продовжує роботу");

        System.out.println("\n4. Обробка власного виключення");

        try {
            CustomerLoader.parseLine(
                    "DL123456,Ivan,Petrenko,abc", 1);

        } catch (InvalidDataException e) {
            System.out.println("Некоректні дані клієнта");
            log.warn("Invalid customer data", e);
        }

        System.out.println("\n5. Створення автомобіля");

        Car car = Car.of(
                "CE1234AB",
                "Toyota Corolla",
                2020,
                65000,
                CarStatus.AVAILABLE
        );

        System.out.println(car);
        log.info("Car created successfully");

        System.out.println("\n6. Перевірка некоректного пробігу");

        try {
            car.setMileage(-100);

        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: некоректний пробіг");
            log.warn("Invalid mileage value", e);

        } finally {
            System.out.println("Поточний пробіг: " + car.getMileage());
        }

        System.out.println("\n7. Завершення роботи");

        log.info("Application completed successfully");

        System.out.println("Програма успішно завершила роботу");
    }
}