package ua.carrental.repository;

import ua.carrental.model.Customer;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Supplier;

public class SearchBenchmark {

    private static final int N = 100000;
    private static final int REPEATS = 9;
    private static final int OPERATIONS = 1000;

    private static volatile Optional<Customer> result;

    private static <E> Optional<E> linearSearch(
            List<E> items, String identity,
            IdentityExtractor<E> extractor) {

        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }

        return Optional.empty();
    }

    private static double measure(
            Supplier<Optional<Customer>> search) {

        long[] times = new long[REPEATS];

        for (int i = 0; i < OPERATIONS; i++) {
            result = search.get();
        }

        for (int i = 0; i < REPEATS; i++) {
            long start = System.nanoTime();

            for (int j = 0; j < OPERATIONS; j++) {
                result = search.get();
            }

            times[i] = System.nanoTime() - start;
        }

        Arrays.sort(times);

        return (double) times[REPEATS / 2] / OPERATIONS;
    }

    public static void main(String[] args) {

        Logger logger = (Logger) LoggerFactory.getLogger(
                GenericRepository.class);

        Level previousLevel = logger.getLevel();
        logger.setLevel(Level.OFF);

        try {
            IdentityExtractor<Customer> extractor =
                    customer -> customer.driverLicense();

            GenericRepository<Customer> repository =
                    new GenericRepository<>(Customer.class, extractor);

            for (int i = 0; i < N; i++) {
                Customer customer = new Customer(
                        "DL" + (100000 + i),
                        "Ivan",
                        "Petrenko",
                        LocalDate.of(1995, 5, 12));

                repository.add(customer);
            }

            List<Customer> customers = repository.findAll();

            String[] identities = {
                    "DL100000",
                    "DL199999",
                    "DL999999"
            };

            String[] scenarios = {
                    "Перший елемент",
                    "Останній елемент",
                    "Відсутній елемент"
            };

            System.out.println("Кількість об'єктів: " + N);
            System.out.println("Час одного пошуку в наносекундах");
            System.out.println();

            System.out.printf("%-25s %15s %15s%n",
                    "Сценарій", "Map", "List");

            for (int i = 0; i < identities.length; i++) {
                String identity = identities[i];

                double mapTime = measure(
                        () -> repository.findByIdentity(identity));

                double listTime = measure(
                        () -> linearSearch(customers,
                                identity, extractor));

                System.out.printf(Locale.US,
                        "%-25s %15.2f %15.2f%n",
                        scenarios[i], mapTime, listTime);
            }

        } finally {
            logger.setLevel(previousLevel);
        }
    }
}