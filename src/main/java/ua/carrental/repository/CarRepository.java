package ua.carrental.repository;

import ua.carrental.model.Car;
import ua.carrental.model.CarStatus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class CarRepository extends GenericRepository<Car> {

    private static final Logger logger =
            LoggerFactory.getLogger(CarRepository.class);

    public CarRepository() {
        super(Car.class, Car::getLicensePlate);
    }

    public List<Car> sortByYear() {
        return findAllSorted(
                (a, b) -> Integer.compare(a.getYear(), b.getYear()),
                "year"
        );
    }

    public List<Car> sortByYearAndMileage() {
        return findAllSorted(
                Comparator.comparingInt(Car::getYear)
                        .reversed()
                        .thenComparingInt(Car::getMileage),
                "year DESC and mileage ASC"
        );
    }

    public List<Car> findByModel(String model) {
        List<Car> result = stream()
                .filter(car -> car.getModel().toLowerCase(Locale.ROOT)
                        .contains(model.toLowerCase(Locale.ROOT)))
                .toList();

        logSearch("model " + model, result.size());

        return result;
    }

    public List<Car> findByYearRange(int min, int max) {
        List<Car> result = stream()
                .filter(car -> car.getYear() >= min
                        && car.getYear() <= max)
                .toList();

        logSearch("year range " + min + "-" + max, result.size());

        return result;
    }

    public List<Car> findAvailableByMileage(int maxMileage) {
        List<Car> result = stream()
                .filter(car -> car.getStatus() == CarStatus.AVAILABLE)
                .filter(car -> car.getMileage() <= maxMileage)
                .toList();

        logSearch("available cars, mileage <= " + maxMileage,
                result.size());

        return result;
    }

    public Optional<Car> findFirstAvailable() {
        Optional<Car> result = stream()
                .filter(car -> car.getStatus() == CarStatus.AVAILABLE)
                .findFirst();

        logSearch("first available car", result.isEmpty() ? 0 : 1);

        return result;
    }

    public List<String> findUniqueModels() {
        List<String> result = stream()
                .map(Car::getModel)
                .distinct()
                .sorted()
                .toList();

        logSearch("unique models", result.size());

        return result;
    }

    public List<Car> findNewestCars(int limit) {
        List<Car> result = stream()
                .sorted(Comparator.comparingInt(Car::getYear).reversed())
                .limit(limit)
                .toList();

        logSearch("newest cars, limit " + limit, result.size());

        return result;
    }

    public Map<CarStatus, List<Car>> groupByStatus() {
        Map<CarStatus, List<Car>> result = stream()
                .collect(Collectors.groupingBy(Car::getStatus));

        logger.info("Grouped cars by status: {} groups", result.size());

        return result;
    }

    public Map<CarStatus, Long> countByStatus() {
        Map<CarStatus, Long> result = stream()
                .collect(Collectors.groupingBy(
                        Car::getStatus,
                        Collectors.counting()
                ));

        logger.info("Counted cars by status: {} groups", result.size());

        return result;
    }

    private void logSearch(String criterion, int count) {
        if (count == 0) {
            logger.warn("Search by {}: no cars found", criterion);
        } else {
            logger.info("Search by {}: {} cars found", criterion, count);
        }
    }
}
