package ua.carrental.api;

import ua.carrental.model.Car;
import ua.carrental.model.CarStatus;
import ua.carrental.repository.CarRepository;
import ua.carrental.repository.SortOrder;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.stream.Stream;

public class CarServlet extends HttpServlet {

    private final CarRepository repository;
    private final JsonSupport json;

    public CarServlet(CarRepository repository,
                      JsonSupport json) {
        this.repository = repository;
        this.json = json;
    }

    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response)
            throws IOException {

        switch (request.getMethod()) {
            case "GET" -> doGet(request, response);
            case "POST" -> doPost(request, response);
            case "PUT" -> doPut(request, response);
            case "DELETE" -> doDelete(request, response);

            default -> {
                response.setHeader(
                        "Allow", "GET, POST, PUT, DELETE");

                throw new ApiException(
                        405, "Method not allowed");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        String identity = getIdentity(request);

        if ("statistics".equals(identity)) {

            json.write(response, 200,
                    repository.stream()
                            .collect(java.util.stream.Collectors
                                    .groupingBy(
                                            Car::getStatus,
                                            java.util.stream.Collectors
                                                    .counting())));
            return;
        }

        if (identity != null) {

            Car car = repository.findByIdentity(identity)
                    .orElseThrow(() -> new ApiException(
                            404, "Car not found"));

            json.write(response, 200, car);
            return;
        }

        validateParameters(request);

        String sort = parameter(request, "sort", "identity");
        String order = parameter(request, "order", "asc");

        SortOrder sortOrder = SortOrder.valueOf(
                order.toUpperCase(Locale.ROOT));

        List<Car> sorted;

        if (sort.equals("identity")) {

            sorted = repository.findAllSortedByIdentity(
                    sortOrder);

        } else {

            Comparator<Car> comparator = switch (sort) {

                case "model" ->
                        Comparator.comparing(Car::getModel);

                case "year" ->
                        Comparator.comparingInt(Car::getYear);

                case "mileage" ->
                        Comparator.comparingInt(Car::getMileage);

                case "status" ->
                        Comparator.comparing(Car::getStatus);

                default -> throw new ApiException(
                        400, "Unknown sort field");
            };

            if (sortOrder == SortOrder.DESC) {
                comparator = comparator.reversed();
            }

            sorted = repository.findAllSorted(comparator);
        }

        Stream<Car> stream = sorted.stream();

        String model = request.getParameter("model");

        if (model != null) {

            if (model.isBlank()) {
                throw new ApiException(
                        400, "Model must not be blank");
            }

            stream = stream.filter(car ->
                    car.getModel()
                            .toLowerCase(Locale.ROOT)
                            .contains(model.toLowerCase(Locale.ROOT)));
        }

        String status = request.getParameter("status");

        if (status != null) {

            CarStatus carStatus = CarStatus.valueOf(
                    status.toUpperCase(Locale.ROOT));

            stream = stream.filter(car ->
                    car.getStatus() == carStatus);
        }

        int minYear = intParameter(request, "minYear", 1900);
        int maxYear = intParameter(request, "maxYear", 9999);

        if (minYear < 1900 || maxYear < minYear) {
            throw new ApiException(
                    400, "Invalid year range");
        }

        stream = stream.filter(car ->
                car.getYear() >= minYear &&
                        car.getYear() <= maxYear);

        int limit = intParameter(
                request, "limit", Integer.MAX_VALUE);

        int offset = intParameter(request, "offset", 0);

        if (limit <= 0 || offset < 0) {
            throw new ApiException(
                    400, "Invalid pagination parameters");
        }

        List<Car> result = stream
                .skip(offset)
                .limit(limit)
                .toList();

        json.write(response, 200, result);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        if (getIdentity(request) != null) {
            throw new ApiException(
                    405, "POST requires collection path");
        }

        Car car = json.readValid(request, Car.class);

        repository.add(car);

        response.setHeader(
                "Location",
                request.getContextPath()
                        + "/api/cars/"
                        + repository.identityOf(car));

        json.write(response, 201, car);
    }

    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        String identity = getIdentity(request);

        if (identity == null) {
            throw new ApiException(
                    405, "PUT requires identity");
        }

        Car car = json.readValid(request, Car.class);

        if (!identity.equals(repository.identityOf(car))) {
            throw new ApiException(
                    400, "Identity mismatch");
        }

        if (!repository.replace(car)) {
            throw new ApiException(
                    404, "Car not found");
        }

        json.write(response, 200, car);
    }

    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response) {

        String identity = getIdentity(request);

        if (identity == null) {
            throw new ApiException(
                    405, "DELETE requires identity");
        }

        if (!repository.removeByIdentity(identity)) {
            throw new ApiException(
                    404, "Car not found");
        }

        response.setStatus(204);
    }

    private String getIdentity(HttpServletRequest request) {

        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            return null;
        }

        String identity = path.substring(1);

        if (identity.isBlank() || identity.contains("/")) {
            throw new ApiException(
                    404, "Unknown path");
        }

        return identity;
    }

    private String parameter(HttpServletRequest request,
                             String name,
                             String defaultValue) {

        String value = request.getParameter(name);

        return value == null ? defaultValue : value;
    }

    private int intParameter(HttpServletRequest request,
                             String name,
                             int defaultValue) {

        String value = request.getParameter(name);

        if (value == null) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value);

        } catch (NumberFormatException e) {
            throw new ApiException(
                    400, "Invalid parameter: " + name);
        }
    }

    private void validateParameters(
            HttpServletRequest request) {

        Set<String> allowed = Set.of(
                "sort", "order", "model", "status",
                "minYear", "maxYear", "limit", "offset");

        for (String name : request.getParameterMap().keySet()) {

            if (!allowed.contains(name)) {
                throw new ApiException(
                        400, "Unknown parameter: " + name);
            }

            if (request.getParameterValues(name).length != 1) {
                throw new ApiException(
                        400, "Repeated parameter: " + name);
            }
        }
    }
}