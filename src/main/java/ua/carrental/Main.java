package ua.carrental;

import ua.carrental.model.*;
import ua.carrental.repository.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        logger.info("Application started");

        CarRepository cars = new CarRepository();
        PaymentRepository payments = new PaymentRepository();

        Car car1 = Car.of("CE1234AB", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE);

        Car car2 = Car.of("CE2345BC", "BMW X5",
                2023, 30000, CarStatus.RENTED);

        Car car3 = Car.of("CE3456CD", "Volkswagen Golf",
                2023, 20000, CarStatus.AVAILABLE);

        Car car4 = Car.of("CE4567DE", "Toyota Corolla",
                2018, 110000, CarStatus.MAINTENANCE);

        Car car5 = Car.of("CE5678EF", "Audi A4",
                2022, 45000, CarStatus.AVAILABLE);

        Customer customer1 = new Customer(
                "DL123456", "Ivan", "Petrenko",
                LocalDate.of(1995, 5, 12));

        Customer customer2 = new Customer(
                "DL234567", "Olena", "Kovalenko",
                LocalDate.of(1998, 8, 20));

        Branch branch = new Branch("Central Branch", "Chernivtsi");

        LocalDate start = LocalDate.now().minusDays(5);
        LocalDate end = start.plusDays(5);

        Rental rental1 = new Rental(
                car1, customer1, branch, start, end);

        Rental rental2 = new Rental(
                car2, customer2, branch, start, end);

        Payment payment1 = new Payment(
                "P001", rental1, 2500.20,
                start, PaymentMethod.CASH);

        Payment payment2 = new Payment(
                "P002", rental2, 2500.70,
                start, PaymentMethod.CREDIT_CARD);

        Payment payment3 = new Payment(
                "P003", rental1, 1800.50,
                start.plusDays(1), PaymentMethod.CASH);

        Payment payment4 = new Payment(
                "P004", rental2, 4500.00,
                start.plusDays(2), PaymentMethod.ONLINE);

        System.out.println("\n1. Наповнення репозиторіїв");

        cars.addAll(List.of(car3, car1, car5, car2, car4));

        payments.addAll(List.of(
                payment3, payment1, payment4, payment2));

        System.out.println("Автомобілів: " + cars.size());
        System.out.println("Платежів: " + payments.size());

        System.out.println("\n2. Природний порядок автомобілів");

        cars.findAllSorted(Comparator.naturalOrder(),
                "natural order").forEach(System.out::println);

        System.out.println("\n3. Природний порядок платежів");

        payments.findAllSorted(Comparator.naturalOrder(),
                "natural order").forEach(System.out::println);

        System.out.println("\n4. Сортування за identity ASC");

        cars.findAllSortedByIdentity(SortOrder.ASC)
                .forEach(System.out::println);

        System.out.println("\n5. Сортування за identity DESC");

        cars.findAllSortedByIdentity(SortOrder.DESC)
                .forEach(System.out::println);

        System.out.println("\n6. Сортування автомобілів за роком");

        cars.sortByYear().forEach(System.out::println);

        System.out.println("\n7. Сортування за роком і пробігом");

        cars.sortByYearAndMileage().forEach(System.out::println);

        System.out.println("\n8. Сортування платежів за сумою");

        payments.sortByAmount().forEach(System.out::println);

        System.out.println("\n9. Сортування платежів за датою і сумою");

        payments.sortByDateAndAmount().forEach(System.out::println);

        System.out.println("\n10. Робота TreeSet");

        TreeSet<Car> set = new TreeSet<>(
                Comparator.comparingInt(Car::getYear));

        System.out.println("Автомобілі рівні: " + car2.equals(car3));

        System.out.println("Перший автомобіль додано: "
                + set.add(car2));

        System.out.println("Другий автомобіль додано: "
                + set.add(car3));

        System.out.println("Кількість елементів: " + set.size());

        System.out.println("\n11. Пошук автомобілів за моделлю");

        cars.findByModel("Toyota").forEach(System.out::println);

        System.out.println("\n12. Пошук автомобілів за роком");

        cars.findByYearRange(2020, 2023)
                .forEach(System.out::println);

        System.out.println("\n13. Доступні автомобілі до 50000 км");

        cars.findAvailableByMileage(50000)
                .forEach(System.out::println);

        System.out.println("\n14. Перший доступний автомобіль");

        cars.findFirstAvailable().ifPresent(System.out::println);

        System.out.println("\n15. Унікальні моделі");

        cars.findUniqueModels().forEach(System.out::println);

        System.out.println("\n16. Два найновіші автомобілі");

        cars.findNewestCars(2).forEach(System.out::println);

        System.out.println("\n17. Пошук платежів за іменем клієнта");

        payments.findByCustomerName("Ivan")
                .forEach(System.out::println);

        System.out.println("\n18. Платежі в діапазоні від 2000 до 3000");

        payments.findByAmountRange(2000, 3000)
                .forEach(System.out::println);

        System.out.println("\n19. Готівкові платежі від 2000 грн");

        payments.findByMethodAndAmount(PaymentMethod.CASH, 2000)
                .forEach(System.out::println);

        System.out.println("\n20. Пошук одного платежу");

        payments.findFirstByMethod(PaymentMethod.CASH)
                .ifPresent(System.out::println);

        System.out.println("\n21. Відсутній результат");

        String result = payments
                .findFirstByMethod(PaymentMethod.DEBIT_CARD)
                .map(Payment::paymentId)
                .orElse("Платіж не знайдено");

        System.out.println(result);

        System.out.println("\n22. Групування автомобілів за статусом");

        cars.groupByStatus().forEach((status, list) ->
                System.out.println(status + ": " + list));

        System.out.println("\n23. Кількість автомобілів за статусом");

        cars.countByStatus().forEach((status, count) ->
                System.out.println(status + ": " + count));

        System.out.println("\n24. Групування платежів");

        payments.groupByMethod().forEach((method, list) ->
                System.out.println(method + ": " + list.size()));

        System.out.println("\n25. Загальна сума платежів");

        System.out.printf(Locale.US, "%.2f грн%n",
                payments.totalAmount());

        System.out.println("\n26. Агрегація порожнього репозиторію");

        PaymentRepository empty = new PaymentRepository();

        System.out.println("Сума: " + empty.totalAmount());

        System.out.println("\n27. Повторне використання стріму");

        Stream<Car> carStream = cars.stream();

        System.out.println("Кількість автомобілів: " + carStream.count());

        try {
            carStream.count();
        } catch (IllegalStateException e) {
            logger.error("Attempt to reuse consumed stream", e);
            System.out.println("Стрім не можна використати повторно");
        }

        logger.info("Application completed successfully");

        System.out.println("\nПрограма успішно завершила роботу");
    }
}