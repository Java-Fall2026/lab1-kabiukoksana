package ua.carrental;

import ua.carrental.api.ApiServer;
import ua.carrental.config.AppConfig;
import ua.carrental.loader.DataLoader;
import ua.carrental.loader.LoadResult;
import ua.carrental.model.Car;
import ua.carrental.model.Payment;
import ua.carrental.repository.CarRepository;
import ua.carrental.repository.PaymentRepository;
import ua.carrental.storage.FileStorage;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        try {
            AppConfig config = AppConfig.load();

            int port = Integer.parseInt(
                    config.get("server.port"));

            Path carsFile = config.getPath("cars.file");
            Path paymentsFile = config.getPath("payments.file");

            Path carsOutput =
                    config.getPath("server.cars.output");

            Path paymentsOutput =
                    config.getPath("server.payments.output");

            CarRepository cars = new CarRepository();
            PaymentRepository payments = new PaymentRepository();

            FileStorage<Car> carStorage =
                    new FileStorage<>(Car.class);

            FileStorage<Payment> paymentStorage =
                    new FileStorage<>(Payment.class);

            try (ValidatorFactory factory =
                         Validation.buildDefaultValidatorFactory()) {

                Validator validator = factory.getValidator();

                DataLoader<Car> carLoader =
                        new DataLoader<>(
                                carStorage, cars, validator);

                DataLoader<Payment> paymentLoader =
                        new DataLoader<>(
                                paymentStorage, payments, validator);

                LoadResult carResult =
                        carLoader.load(carsFile);

                LoadResult paymentResult =
                        paymentLoader.load(paymentsFile);

                printResult("Автомобілі", carResult);
                printResult("Платежі", paymentResult);

                ApiServer server = new ApiServer(
                        port, cars, payments, validator);

                server.start();

                Runtime.getRuntime().addShutdownHook(
                        new Thread(() -> {

                            try {
                                server.stop();

                                carStorage.save(
                                        carsOutput, cars.findAll());

                                paymentStorage.save(
                                        paymentsOutput,
                                        payments.findAll());

                                logger.info(
                                        "Repository data saved");

                                System.out.println(
                                        "Дані успішно збережено");

                            } catch (Exception e) {

                                logger.error(
                                        "Shutdown failed", e);
                            }
                        })
                );

                System.out.println();
                System.out.println("Сервер успішно запущено");

                System.out.println(
                        "Адреса: http://localhost:" + server.port());

                System.out.println(
                        "Автомобілі: http://localhost:"
                                + server.port() + "/api/cars");

                System.out.println(
                        "Платежі: http://localhost:"
                                + server.port() + "/api/payments");

                System.out.println(
                        "Для зупинки сервера натисніть Ctrl+C");

                server.join();
            }

        } catch (Exception e) {

            logger.error("Application failed", e);

            System.out.println(
                    "Помилка запуску програми: " + e.getMessage());
        }
    }

    private static void printResult(
            String title, LoadResult result) {

        System.out.println();
        System.out.println(title);
        System.out.println(
                "Прочитано: " + result.readCount());

        System.out.println(
                "Додано: " + result.addedCount());

        System.out.println(
                "Відкинуто: " + result.rejectedCount());

        result.rejected().forEach(record ->
                System.out.println(
                        "Запис №" + record.recordNumber()
                                + ": " + record.field()
                                + " - " + record.message()));
    }
}