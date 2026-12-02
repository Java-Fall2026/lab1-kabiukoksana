package ua.carrental;

import ua.carrental.model.*;
import ua.carrental.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class DomainRepositoryTest {

    private CarRepository cars;
    private PaymentRepository payments;

    private Car car1;
    private Car car2;
    private Car car3;
    private Car car4;

    private Payment payment1;
    private Payment payment2;
    private Payment payment3;

    @BeforeEach
    void setUp() {
        cars = new CarRepository();
        payments = new PaymentRepository();

        car1 = Car.of("CE1234AB", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE);

        car2 = Car.of("CE2345BC", "BMW X5",
                2023, 30000, CarStatus.RENTED);

        car3 = Car.of("CE3456CD", "Toyota Corolla",
                2023, 20000, CarStatus.AVAILABLE);

        car4 = Car.of("CE4567DE", "Audi A4",
                2018, 15000, CarStatus.MAINTENANCE);

        cars.addAll(List.of(car3, car1, car4, car2));

        Customer customer = new Customer(
                "DL123456", "Ivan", "Petrenko",
                LocalDate.of(1995, 5, 12));

        Branch branch = new Branch(
                "Central Branch", "Chernivtsi");

        LocalDate start = LocalDate.of(2025, 1, 1);

        Rental rental = new Rental(
                car1, customer, branch,
                start, start.plusDays(5));

        payment1 = new Payment(
                "P001", rental, 1000.20,
                start, PaymentMethod.CASH);

        payment2 = new Payment(
                "P002", rental, 1000.70,
                start, PaymentMethod.CREDIT_CARD);

        payment3 = new Payment(
                "P003", rental, 2000.00,
                start.plusDays(1), PaymentMethod.CASH);

        payments.addAll(List.of(payment3, payment2, payment1));
    }

    @Test
    @DisplayName("Natural car order")
    void naturalCarOrder() {
        List<Car> result = new ArrayList<>(cars.findAll());

        Collections.sort(result);

        assertEquals(List.of(car1, car2, car3, car4), result);
    }

    @Test
    @DisplayName("Natural payment order")
    void naturalPaymentOrder() {
        List<Payment> result = new ArrayList<>(payments.findAll());

        Collections.sort(result);

        assertEquals(List.of(payment1, payment2, payment3), result);
    }

    @Test
    @DisplayName("Car natural order is consistent with equals")
    void carComparableContract() {
        Car copy = Car.of("CE1234AB", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE);

        assertEquals(car1, copy);
        assertEquals(0, car1.compareTo(copy));
    }

    @Test
    @DisplayName("Payment natural order is consistent with equals")
    void paymentComparableContract() {
        Payment copy = new Payment(
                payment1.paymentId(),
                payment1.rental(),
                payment1.amount(),
                payment1.paymentDate(),
                payment1.paymentMethod());

        assertEquals(payment1, copy);
        assertEquals(0, payment1.compareTo(copy));
    }

    @Test
    @DisplayName("Different payments with equal amounts")
    void equalAmounts() {
        Payment other = new Payment(
                "P004",
                payment1.rental(),
                payment1.amount(),
                payment1.paymentDate(),
                payment1.paymentMethod());

        assertNotEquals(payment1, other);
        assertNotEquals(0, payment1.compareTo(other));
    }

    @Test
    @DisplayName("Cars sorted by year")
    void sortByYear() {
        List<Car> result = cars.sortByYear();

        assertEquals(car4, result.get(0));
        assertEquals(2023, result.get(3).getYear());
    }

    @Test
    @DisplayName("Multi-level car sorting")
    void multiLevelSorting() {
        assertEquals(
                List.of(car3, car2, car1, car4),
                cars.sortByYearAndMileage()
        );
    }

    @Test
    @DisplayName("Identity sorting in both directions")
    void identitySorting() {
        List<Car> asc =
                cars.findAllSortedByIdentity(SortOrder.ASC);

        List<Car> desc = new ArrayList<>(
                cars.findAllSortedByIdentity(SortOrder.DESC));

        Collections.reverse(desc);

        assertEquals(List.of(car1, car2, car3, car4), asc);
        assertEquals(asc, desc);
    }

    @Test
    @DisplayName("Fractional payment amounts")
    void fractionalAmounts() {
        assertTrue(payment1.compareTo(payment2) < 0);

        assertEquals(
                List.of(payment1, payment2, payment3),
                payments.sortByAmount()
        );
    }

    @Test
    @DisplayName("Multi-level payment sorting")
    void paymentMultiLevelSorting() {
        assertEquals(
                List.of(payment3, payment1, payment2),
                payments.sortByDateAndAmount()
        );
    }

    @Test
    @DisplayName("TreeSet uses comparator equality")
    void treeSetComparator() {
        TreeSet<Car> set = new TreeSet<>(
                Comparator.comparingInt(Car::getYear));

        assertNotEquals(car2, car3);
        assertTrue(set.add(car2));
        assertFalse(set.add(car3));
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("Search cars by model")
    void searchByModel() {
        List<Car> result = cars.findByModel("toyota");

        assertEquals(2, result.size());
        assertTrue(result.contains(car1));
        assertTrue(result.contains(car3));
    }

    @Test
    @DisplayName("Search cars by year range")
    void searchByYearRange() {
        assertEquals(
                List.of(car1),
                cars.findByYearRange(2020, 2022)
        );
    }

    @Test
    @DisplayName("Search cars by two conditions")
    void searchAvailableByMileage() {
        assertEquals(
                List.of(car3),
                cars.findAvailableByMileage(50000)
        );
    }

    @Test
    @DisplayName("Find first available car")
    void firstAvailableCar() {
        Optional<Car> result = cars.findAll().stream()
                .filter(car -> car.getStatus() == CarStatus.AVAILABLE)
                .findFirst();

        assertTrue(result.isPresent());
        assertEquals(CarStatus.AVAILABLE,
                result.orElseThrow().getStatus());
    }

    @Test
    @DisplayName("Empty search result")
    void emptySearchResult() {
        assertTrue(cars.findByModel("Mercedes").isEmpty());
    }

    @Test
    @DisplayName("Empty optional result")
    void emptyOptional() {
        assertEquals(
                Optional.empty(),
                cars.findByIdentity("AA0000AA")
        );
    }

    @Test
    @DisplayName("Search range boundaries")
    void rangeBoundaries() {
        List<Car> result = cars.findByYearRange(2023, 2023);

        assertEquals(2, result.size());
        assertTrue(result.contains(car2));
        assertTrue(result.contains(car3));
    }

    @Test
    @DisplayName("Grouping cars by status")
    void groupingCars() {
        Map<CarStatus, List<Car>> groups = cars.findAll().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Car::getStatus));

        assertEquals(3, groups.size());
        assertEquals(2, groups.get(CarStatus.AVAILABLE).size());
    }

    @Test
    @DisplayName("Count payments by method")
    void countPayments() {
        Map<PaymentMethod, Long> result = payments.findAll().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Payment::paymentMethod,
                        java.util.stream.Collectors.counting()));

        assertEquals(2L, result.get(PaymentMethod.CASH));
        assertEquals(1L, result.get(PaymentMethod.CREDIT_CARD));
    }

    @Test
    @DisplayName("Total payment amount")
    void totalAmount() {
        double total = payments.findAll().stream()
                .mapToDouble(Payment::amount)
                .sum();

        assertEquals(4000.90, total, 0.001);
    }

    @Test
    @DisplayName("Aggregation of empty repository")
    void emptyAggregation() {
        PaymentRepository empty = new PaymentRepository();

        double total = empty.findAll().stream()
                .mapToDouble(Payment::amount)
                .sum();

        assertEquals(0.0, total, 0.001);
    }

    @Test
    @DisplayName("Stream cannot be reused")
    void streamReuse() {
        Stream<Car> stream = cars.findAll().stream();

        assertEquals(4L, stream.count());

        assertThrows(
                IllegalStateException.class,
                () -> stream.count()
        );
    }
}