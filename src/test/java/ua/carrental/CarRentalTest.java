package ua.carrental;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import ua.carrental.model.*;
import ua.carrental.loader.CustomerLoader;
import ua.carrental.loader.BranchLoader;
import ua.carrental.exception.InvalidDataException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

class CarRentalTest {

    @Test
    @DisplayName("Valid customer creation")
    void testCustomerCreation() {
        Customer customer = new Customer(
                "DL123456", "Ivan", "Petrenko",
                LocalDate.of(1995, 5, 12)
        );

        assertEquals("Ivan", customer.firstName());
        assertEquals("DL123456", customer.driverLicense());
    }

    @Test
    @DisplayName("Valid branch creation")
    void testBranchCreation() {
        Branch branch = new Branch("Central Branch", "Chernivtsi");

        assertEquals("Central Branch", branch.name());
        assertEquals("Chernivtsi", branch.location());
    }

    @Test
    @DisplayName("Valid customer CSV row")
    void testValidCustomerLine() throws InvalidDataException {
        Customer customer = CustomerLoader.parseLine(
                "DL123456,Ivan,Petrenko,1995-05-12", 2
        );

        assertEquals("Ivan", customer.firstName());
    }

    @Test
    @DisplayName("Customer with empty first name")
    void testEmptyFirstName() {
        InvalidDataException e = assertThrows(
                InvalidDataException.class,
                () -> CustomerLoader.parseLine(
                        "DL123456,,Petrenko,1995-05-12", 5)
        );

        assertTrue(e.getMessage().contains("Line 5"));
        assertInstanceOf(IllegalArgumentException.class, e.getCause());
    }

    @Test
    @DisplayName("Customer under minimum age")
    void testUnderageCustomer() {
        assertThrows(
                InvalidDataException.class,
                () -> CustomerLoader.parseLine(
                        "DL123456,Ivan,Petrenko,2020-04-12", 6)
        );
    }

    @Test
    @DisplayName("Invalid birth date format")
    void testInvalidDate() {
        InvalidDataException e = assertThrows(
                InvalidDataException.class,
                () -> CustomerLoader.parseLine(
                        "DL123456,Ivan,Petrenko,abc", 7)
        );

        assertInstanceOf(DateTimeParseException.class, e.getCause());
    }

    @Test
    @DisplayName("Invalid number of CSV fields")
    void testInvalidBranchLine() {
        InvalidDataException e = assertThrows(
                InvalidDataException.class,
                () -> BranchLoader.parseLine("North Branch", 7)
        );

        assertTrue(e.getMessage().contains("Line 7"));
    }

    @Test
    @DisplayName("Invalid mileage value")
    void testInvalidMileage() {
        Car car = Car.of(
                "CE1234AB", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> car.setMileage(-100)
        );

        assertEquals(65000, car.getMileage());
    }

    @Test
    @DisplayName("Rental days calculation")
    void testRentalDays() {
        Car car = Car.of(
                "CE1234AB", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE
        );

        Customer customer = new Customer(
                "DL123456", "Ivan", "Petrenko",
                LocalDate.of(1995, 5, 12)
        );

        Branch branch = new Branch("Central Branch", "Chernivtsi");

        Rental rental = new Rental(
                car, customer, branch,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 6)
        );

        assertEquals(5, rental.rentalDays());
    }

    @Test
    @DisplayName("Car status availability")
    void testCarStatus() {
        assertTrue(CarStatus.AVAILABLE.isAvailable());
        assertFalse(CarStatus.RENTED.isAvailable());
    }
}