package ua.carrental.loader;

import ua.carrental.exception.InvalidDataException;
import ua.carrental.model.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CustomerLoader {

    private static final Logger log =
            LoggerFactory.getLogger(CustomerLoader.class);

    public static Customer parseLine(String line, int lineNumber)
            throws InvalidDataException {

        String[] parts = line.split(",", -1);

        if (parts.length != 4) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": expected 4 fields");
        }

        try {
            return new Customer(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    LocalDate.parse(parts[3].trim())
            );
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    public static List<Customer> load(Path path) {

        List<Customer> customers = new ArrayList<>();

        log.info("Reading customers from {}", path);

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            reader.readLine();

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    Customer customer = parseLine(line, lineNumber);
                    customers.add(customer);

                    log.info("Customer created at line {}", lineNumber);

                } catch (InvalidDataException e) {
                    log.warn("Invalid customer: {}", e.getMessage(), e);
                }
            }

            log.info("Loaded {} customers", customers.size());

        } catch (IOException | SecurityException e) {
            log.error("Cannot read file {}", path, e);

        } finally {
            log.info("Customer loading attempt finished");
        }

        return customers;
    }
}
