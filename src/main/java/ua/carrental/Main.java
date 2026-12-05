package ua.carrental;

import ua.carrental.config.AppConfig;
import ua.carrental.loader.*;
import ua.carrental.model.*;
import ua.carrental.repository.*;
import ua.carrental.storage.FileStorage;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            AppConfig config = AppConfig.load();

            Path carsFile = config.getPath("cars.file");
            Path paymentsFile = config.getPath("payments.file");
            Path brokenFile = config.getPath("broken.file");
            Path savedFile = config.getPath("cars.saved.file");

            System.out.println("Лабораторна робота №6");
            System.out.println("Файли, серіалізація та валідація");

            System.out.println("\n1. Читання конфігурації");

            System.out.println("Автомобілі: " + carsFile);
            System.out.println("Платежі: " + paymentsFile);
            System.out.println("Пошкоджений файл: " + brokenFile);
            System.out.println("Файл збереження: " + savedFile);

            logger.info("Configuration loaded");

            CarRepository cars = new CarRepository();
            PaymentRepository payments = new PaymentRepository();

            FileStorage<Car> carStorage =
                    new FileStorage<>(Car.class);

            FileStorage<Payment> paymentStorage =
                    new FileStorage<>(Payment.class);

            DataLoader<Car> carLoader =
                    new DataLoader<>(carStorage, cars, validator);

            DataLoader<Payment> paymentLoader =
                    new DataLoader<>(paymentStorage, payments, validator);

            System.out.println("\n2. Завантаження автомобілів JSON");

            LoadResult carResult = carLoader.load(carsFile);
            printResult(carResult);

            System.out.println("\n3. Завантаження платежів YAML");

            LoadResult paymentResult =
                    paymentLoader.load(paymentsFile);

            printResult(paymentResult);

            System.out.println("\n4. Автомобілі в репозиторії");

            cars.findAll().forEach(System.out::println);

            System.out.println("\n5. Платежі в репозиторії");

            payments.findAll().forEach(payment ->
                    System.out.println(
                            payment.paymentId() +
                                    " | " + payment.amount() +
                                    " грн | " + payment.paymentDate() +
                                    " | " + payment.paymentMethod()));

            System.out.println("\n6. Завантаження пошкодженого файлу");

            LoadResult brokenResult =
                    carLoader.load(brokenFile);

            printResult(brokenResult);

            System.out.println("\n7. Зміна вмісту репозиторію");

            Car newCar = Car.of(
                    "CE2026AA",
                    "Toyota Camry",
                    2024,
                    12000,
                    CarStatus.AVAILABLE
            );

            if (validator.validate(newCar).isEmpty()) {
                cars.addIfAbsent(newCar);
            }

            cars.removeByIdentity("CE1002AA");

            System.out.println("Кількість автомобілів: "
                    + cars.size());

            System.out.println("\n8. Збереження автомобілів");

            List<Car> original = cars.findAll();

            carStorage.save(savedFile, original);

            System.out.println("Дані збережено у файл: "
                    + savedFile);

            logger.info("Saved {} cars to {}",
                    original.size(), savedFile);

            System.out.println("\n9. Повторне завантаження");

            CarRepository restoredCars = new CarRepository();

            DataLoader<Car> restoredLoader =
                    new DataLoader<>(
                            carStorage, restoredCars, validator);

            LoadResult restoredResult =
                    restoredLoader.load(savedFile);

            printResult(restoredResult);

            System.out.println("\n10. Порівняння даних");

            List<Car> restored = restoredCars.findAll();

            boolean equal = original.size() == restored.size();

            if (equal) {
                for (int i = 0; i < original.size(); i++) {

                    Car a = original.get(i);
                    Car b = restored.get(i);

                    if (!a.equals(b) ||
                            !a.getModel().equals(b.getModel()) ||
                            a.getYear() != b.getYear() ||
                            a.getMileage() != b.getMileage() ||
                            a.getStatus() != b.getStatus()) {

                        equal = false;
                        break;
                    }
                }
            }

            System.out.println("Початкова кількість: "
                    + original.size());

            System.out.println("Відновлена кількість: "
                    + restored.size());

            System.out.println("Дані збігаються: "
                    + (equal ? "Так" : "Ні"));

            logger.info("Round-trip comparison: {}", equal);

            System.out.println("\nПрограма завершила роботу");

            logger.info("Application completed successfully");

        } catch (IOException | IllegalArgumentException e) {

            logger.error("Application error", e);

            System.out.println("Помилка: " + e.getMessage());
        }
    }

    private static void printResult(LoadResult result) {

        System.out.println("Прочитано: " + result.readCount());
        System.out.println("Додано: " + result.addedCount());
        System.out.println("Відкинуто: " + result.rejectedCount());

        if (!result.rejected().isEmpty()) {

            System.out.println("Відкинуті записи:");

            for (RejectedRecord record : result.rejected()) {

                System.out.println(
                        "Запис №" + record.recordNumber() +
                                " | Поле: " + record.field() +
                                " | Причина: " + record.message()
                );
            }
        }
    }
}