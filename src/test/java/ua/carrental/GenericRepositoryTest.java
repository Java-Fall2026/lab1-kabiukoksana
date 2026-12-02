package ua.carrental;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import ua.carrental.model.*;
import ua.carrental.repository.GenericRepository;
import ua.carrental.exception.DuplicateIdentityException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GenericRepositoryTest {

    private GenericRepository<Customer> repository;
    private Customer customer;

    @BeforeEach
    void setUp() {
        repository = new GenericRepository<>(
                Customer.class, c -> c.driverLicense());

        customer = new Customer(
                "DL123456", "Ivan", "Petrenko",
                LocalDate.of(1995, 5, 12));
    }

    @Test
    @DisplayName("Add and find customer")
    void testAddAndFind() {
        repository.add(customer);

        assertEquals(customer,
                repository.findByIdentity("DL123456").orElseThrow());
    }

    @Test
    @DisplayName("Find missing customer")
    void testFindMissing() {
        assertTrue(repository.findByIdentity("DL000000").isEmpty());
    }

    @Test
    @DisplayName("Duplicate identity exception")
    void testDuplicate() {
        repository.add(customer);

        DuplicateIdentityException exception = assertThrows(
                DuplicateIdentityException.class,
                () -> repository.add(customer));

        assertTrue(exception.getMessage().contains("DL123456"));
        assertTrue(exception.getMessage().contains("Customer"));
    }

    @Test
    @DisplayName("Add existing customer if absent")
    void testAddIfAbsentDuplicate() {
        repository.add(customer);

        assertFalse(repository.addIfAbsent(customer));
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("Add new customer if absent")
    void testAddIfAbsentNew() {
        assertTrue(repository.addIfAbsent(customer));
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("Remove existing customer")
    void testRemoveExisting() {
        repository.add(customer);

        assertTrue(repository.removeByIdentity("DL123456"));
        assertEquals(0, repository.size());
    }

    @Test
    @DisplayName("Remove missing customer")
    void testRemoveMissing() {
        assertFalse(repository.removeByIdentity("DL000000"));
    }

    @Test
    @DisplayName("Find all returns unmodifiable list")
    void testFindAll() {
        repository.add(customer);

        List<Customer> customers = repository.findAll();

        assertThrows(UnsupportedOperationException.class,
                customers::clear);

        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("Repository supports different types")
    void testDifferentTypes() {
        GenericRepository<Car> cars =
                new GenericRepository<>(
                        Car.class, c -> c.getLicensePlate());

        Car car = Car.of("CE1234AB", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE);

        cars.add(car);
        repository.add(customer);

        assertEquals(car,
                cars.findByIdentity("CE1234AB").orElseThrow());

        assertEquals(customer,
                repository.findByIdentity("DL123456").orElseThrow());
    }

    @Test
    @DisplayName("Reject null item")
    void testNullItem() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.add(null));
    }

    @Test
    @DisplayName("Reject blank identity")
    void testBlankIdentity() {
        GenericRepository<Customer> invalidRepository =
                new GenericRepository<>(Customer.class, c -> " ");

        assertThrows(IllegalArgumentException.class,
                () -> invalidRepository.add(customer));
    }

    @Test
    @DisplayName("Add collection of customers")
    void testAddAll() {
        Customer second = new Customer(
                "DL234567", "Olena", "Kovalenko",
                LocalDate.of(1998, 8, 20));

        repository.addAll(List.of(customer, second));

        assertEquals(2, repository.size());
        assertTrue(repository.findByIdentity("DL234567").isPresent());
    }
}