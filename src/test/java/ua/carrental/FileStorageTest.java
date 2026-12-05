package ua.carrental;

import ua.carrental.config.AppConfig;
import ua.carrental.loader.*;
import ua.carrental.model.*;
import ua.carrental.repository.*;
import ua.carrental.storage.FileStorage;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {

    @TempDir
    Path tempDir;

    private static ValidatorFactory factory;
    private static Validator validator;

    private Car car;
    private Rental rental;
    private Payment payment;

    private FileStorage<Car> carStorage;
    private FileStorage<Payment> paymentStorage;

    @BeforeAll
    static void initValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    @BeforeEach
    void setUp() {

        carStorage = new FileStorage<>(Car.class);
        paymentStorage = new FileStorage<>(Payment.class);

        car = Car.of(
                "CE1234AB",
                "Toyota Corolla",
                2020,
                65000,
                CarStatus.AVAILABLE
        );

        Customer customer = new Customer(
                "DL123456",
                "Ivan",
                "Petrenko",
                LocalDate.of(1995, 5, 12)
        );

        Branch branch = new Branch(
                "Central Branch", "Chernivtsi");

        rental = new Rental(
                car,
                customer,
                branch,
                LocalDate.of(2026, 11, 2),
                LocalDate.of(2026, 11, 7)
        );

        payment = new Payment(
                "P001",
                rental,
                2500.50,
                LocalDate.of(2026, 11, 3),
                PaymentMethod.CASH
        );
    }

    @Test
    @DisplayName("JSON save and load")
    void jsonSaveAndLoad() throws Exception {

        Path file = tempDir.resolve("cars.json");

        carStorage.save(file, List.of(car));

        List<Car> result = carStorage.load(file);

        assertEquals(List.of(car), result);
        assertEquals(car.getModel(), result.get(0).getModel());
        assertEquals(car.getYear(), result.get(0).getYear());
        assertEquals(car.getMileage(), result.get(0).getMileage());
        assertEquals(car.getStatus(), result.get(0).getStatus());
    }

    @Test
    @DisplayName("YAML save and load")
    void yamlSaveAndLoad() throws Exception {

        Path file = tempDir.resolve("payments.yaml");

        paymentStorage.save(file, List.of(payment));

        List<Payment> result = paymentStorage.load(file);

        assertEquals(List.of(payment), result);
    }

    @Test
    @DisplayName("YML extension support")
    void ymlExtension() throws Exception {

        Path file = tempDir.resolve("payments.yml");

        paymentStorage.save(file, List.of(payment));

        assertEquals(
                List.of(payment),
                paymentStorage.load(file)
        );
    }

    @Test
    @DisplayName("Dates are stored in ISO format")
    void isoDateFormat() throws Exception {

        Path json = tempDir.resolve("payments.json");
        Path yaml = tempDir.resolve("payments.yaml");

        paymentStorage.save(json, List.of(payment));
        paymentStorage.save(yaml, List.of(payment));

        assertEquals(
                "2026-11-03",
                paymentStorage.readRecords(json)
                        .get(0).get("paymentDate").asText()
        );

        assertTrue(
                paymentStorage.readRecords(json)
                        .get(0).get("paymentDate").isTextual()
        );

        assertEquals(
                "2026-11-03",
                paymentStorage.readRecords(yaml)
                        .get(0).get("paymentDate").asText()
        );

        assertTrue(
                paymentStorage.readRecords(yaml)
                        .get(0).get("paymentDate").isTextual()
        );
    }

    @Test
    @DisplayName("Unknown file extension")
    void unknownExtension() {

        Path file = tempDir.resolve("cars.txt");

        assertThrows(
                IllegalArgumentException.class,
                () -> carStorage.save(file, List.of(car))
        );
    }

    @Test
    @DisplayName("Valid car passes validation")
    void validCar() {

        assertTrue(validator.validate(car).isEmpty());
    }

    @Test
    @DisplayName("Empty car model is rejected")
    void emptyModel() {

        Car invalid = Car.of(
                "CE1234AB", "", 2020,
                65000, CarStatus.AVAILABLE
        );

        assertViolation(invalid, "model");
    }

    @Test
    @DisplayName("Invalid license plate is rejected")
    void invalidLicensePlate() {

        Car invalid = Car.of(
                "INVALID", "Toyota", 2020,
                65000, CarStatus.AVAILABLE
        );

        assertViolation(invalid, "licensePlate");
    }

    @Test
    @DisplayName("Invalid year is rejected")
    void invalidYear() {

        Car invalid = Car.of(
                "CE1234AB", "Toyota", 1800,
                65000, CarStatus.AVAILABLE
        );

        assertViolation(invalid, "year");
    }

    @Test
    @DisplayName("Negative mileage is rejected")
    void negativeMileage() {

        Car invalid = Car.of(
                "CE1234AB", "Toyota", 2020,
                -100, CarStatus.AVAILABLE
        );

        assertViolation(invalid, "mileage");
    }

    @Test
    @DisplayName("Excessive mileage is rejected")
    void excessiveMileage() {

        Car invalid = Car.of(
                "CE1234AB", "Toyota", 2020,
                3000000, CarStatus.AVAILABLE
        );

        assertViolation(invalid, "mileage");
    }

    @Test
    @DisplayName("Null car status is rejected")
    void nullStatus() {

        Car invalid = Car.of(
                "CE1234AB", "Toyota", 2020,
                65000, null
        );

        assertViolation(invalid, "status");
    }

    @Test
    @DisplayName("Negative payment amount is rejected")
    void negativePayment() {

        Payment invalid = new Payment(
                "P002", rental, -500,
                LocalDate.of(2026, 11, 3),
                PaymentMethod.CASH
        );

        assertViolation(invalid, "amount");
    }

    @Test
    @DisplayName("Empty payment identity is rejected")
    void emptyPaymentId() {

        Payment invalid = new Payment(
                "", rental, 1000,
                LocalDate.of(2026, 11, 3),
                PaymentMethod.CASH
        );

        assertViolation(invalid, "paymentId");
    }

    @Test
    @DisplayName("Null payment method is rejected")
    void nullPaymentMethod() {

        Payment invalid = new Payment(
                "P002", rental, 1000,
                LocalDate.of(2026, 11, 3),
                null
        );

        assertViolation(invalid, "paymentMethod");
    }

    @Test
    @DisplayName("Valid payment date passes validation")
    void validPaymentDate() {

        assertTrue(validator.validate(payment).isEmpty());
    }

    @Test
    @DisplayName("Payment before rental start is rejected")
    void invalidPaymentDate() {

        Payment invalid = new Payment(
                "P002", rental, 1000,
                LocalDate.of(2026, 11, 1),
                PaymentMethod.CASH
        );

        assertTrue(
                validator.validate(invalid).stream()
                        .anyMatch(v -> v.getConstraintDescriptor()
                                .getAnnotation()
                                .annotationType()
                                .getSimpleName()
                                .equals("ValidPaymentDate"))
        );
    }

    @Test
    @DisplayName("Rental end before start is rejected")
    void invalidRentalDates() {

        Rental invalid = new Rental(
                rental.car(),
                rental.customer(),
                rental.branch(),
                LocalDate.of(2026, 11, 7),
                LocalDate.of(2026, 11, 2)
        );

        assertTrue(
                validator.validate(invalid).stream()
                        .anyMatch(v -> v.getConstraintDescriptor()
                                .getAnnotation()
                                .annotationType()
                                .getSimpleName()
                                .equals("ValidRentalDates"))
        );
    }

    @Test
    @DisplayName("Loader rejects invalid records")
    void loadInvalidRecords() throws Exception {

        Path file = tempDir.resolve("cars.json");

        Car invalid1 = Car.of(
                "CE2345BC", "", 2020,
                30000, CarStatus.AVAILABLE
        );

        Car invalid2 = Car.of(
                "CE3456CD", "BMW", 2023,
                -100, CarStatus.RENTED
        );

        carStorage.save(
                file,
                List.of(car, invalid1, invalid2)
        );

        CarRepository repository = new CarRepository();

        DataLoader<Car> loader = new DataLoader<>(
                carStorage, repository, validator
        );

        LoadResult result = loader.load(file);

        assertEquals(3, result.readCount());
        assertEquals(1, result.addedCount());
        assertEquals(2, result.rejectedCount());
        assertEquals(1, repository.size());
        assertEquals(List.of(car), repository.findAll());
    }

    @Test
    @DisplayName("All validation violations are returned")
    void multipleViolations() throws Exception {

        Path file = tempDir.resolve("invalid.json");

        Car invalid = Car.of(
                "CE2345BC", "", 1800,
                -100, CarStatus.AVAILABLE
        );

        carStorage.save(file, List.of(invalid));

        CarRepository repository = new CarRepository();

        DataLoader<Car> loader = new DataLoader<>(
                carStorage, repository, validator
        );

        LoadResult result = loader.load(file);

        assertEquals(1, result.readCount());
        assertEquals(0, result.addedCount());
        assertEquals(1, result.rejectedCount());

        assertTrue(result.rejected().stream()
                .anyMatch(r -> r.field().equals("model")));

        assertTrue(result.rejected().stream()
                .anyMatch(r -> r.field().equals("year")));

        assertTrue(result.rejected().stream()
                .anyMatch(r -> r.field().equals("mileage")));
    }

    @Test
    @DisplayName("Duplicate identity is rejected")
    void duplicateIdentity() throws Exception {

        Path file = tempDir.resolve("duplicates.json");

        carStorage.save(file, List.of(car, car));

        CarRepository repository = new CarRepository();

        DataLoader<Car> loader = new DataLoader<>(
                carStorage, repository, validator
        );

        LoadResult result = loader.load(file);

        assertEquals(2, result.readCount());
        assertEquals(1, result.addedCount());
        assertEquals(1, result.rejectedCount());
        assertEquals(1, repository.size());

        assertEquals(
                "identity",
                result.rejected().get(0).field()
        );

        assertEquals(
                2,
                result.rejected().get(0).recordNumber()
        );
    }

    @Test
    @DisplayName("Broken JSON does not stop loading")
    void brokenJson() throws Exception {

        Path file = tempDir.resolve("broken.json");

        Files.writeString(file, "[{\"model\": }]");

        CarRepository repository = new CarRepository();

        DataLoader<Car> loader = new DataLoader<>(
                carStorage, repository, validator
        );

        LoadResult result = assertDoesNotThrow(
                () -> loader.load(file)
        );

        assertEquals(0, result.readCount());
        assertEquals(0, result.addedCount());
        assertEquals(1, result.rejectedCount());
        assertEquals("file", result.rejected().get(0).field());
        assertEquals(0, repository.size());
    }

    @Test
    @DisplayName("Missing file does not stop loading")
    void missingFile() {

        Path file = tempDir.resolve("missing.json");

        CarRepository repository = new CarRepository();

        DataLoader<Car> loader = new DataLoader<>(
                carStorage, repository, validator
        );

        LoadResult result = assertDoesNotThrow(
                () -> loader.load(file)
        );

        assertEquals(0, result.readCount());
        assertEquals(0, result.addedCount());
        assertEquals(1, result.rejectedCount());
        assertEquals("file", result.rejected().get(0).field());
    }

    @Test
    @DisplayName("Configuration returns correct path")
    void configurationPath() {

        Properties properties = new Properties();

        Path file = tempDir.resolve("cars.json");

        properties.setProperty("cars.file", file.toString());

        AppConfig config = new AppConfig(properties);

        assertEquals(file, config.getPath("cars.file"));
    }

    @Test
    @DisplayName("Missing configuration key")
    void missingConfigurationKey() {

        AppConfig config = new AppConfig(new Properties());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> config.getPath("cars.file")
        );

        assertTrue(
                exception.getMessage().contains("cars.file")
        );
    }

    private <T> void assertViolation(T item, String field) {

        assertTrue(
                validator.validate(item).stream()
                        .anyMatch(v -> v.getPropertyPath()
                                .toString().equals(field))
        );
    }
}