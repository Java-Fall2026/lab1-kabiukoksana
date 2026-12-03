package ua.carrental.api;

import ua.carrental.model.Payment;
import ua.carrental.model.PaymentMethod;
import ua.carrental.repository.PaymentRepository;
import ua.carrental.repository.SortOrder;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.Collectors;

public class PaymentServlet extends HttpServlet {

    private final PaymentRepository repository;
    private final JsonSupport json;

    public PaymentServlet(PaymentRepository repository,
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

            List<Payment> payments = repository.findAll();

            Map<PaymentMethod, Long> grouped = payments.stream()
                    .collect(Collectors.groupingBy(
                            Payment::paymentMethod,
                            Collectors.counting()));

            double total = payments.stream()
                    .mapToDouble(Payment::amount)
                    .sum();

            json.write(response, 200, Map.of(
                    "totalAmount", total,
                    "count", payments.size(),
                    "byMethod", grouped
            ));

            return;
        }

        if (identity != null) {

            Payment payment = repository.findByIdentity(identity)
                    .orElseThrow(() -> new ApiException(
                            404, "Payment not found"));

            json.write(response, 200, payment);
            return;
        }

        validateParameters(request);

        String sort = parameter(request, "sort", "identity");
        String order = parameter(request, "order", "asc");

        SortOrder sortOrder = SortOrder.valueOf(
                order.toUpperCase(Locale.ROOT));

        List<Payment> sorted;

        if (sort.equals("identity")) {

            sorted = repository.findAllSortedByIdentity(
                    sortOrder);

        } else {

            Comparator<Payment> comparator = switch (sort) {

                case "amount" ->
                        Comparator.comparingDouble(
                                Payment::amount);

                case "date" ->
                        Comparator.comparing(
                                Payment::paymentDate);

                case "method" ->
                        Comparator.comparing(
                                Payment::paymentMethod);

                default -> throw new ApiException(
                        400, "Unknown sort field");
            };

            if (sortOrder == SortOrder.DESC) {
                comparator = comparator.reversed();
            }

            sorted = repository.findAllSorted(comparator);
        }

        Stream<Payment> stream = sorted.stream();

        String method = request.getParameter("method");

        if (method != null) {

            PaymentMethod paymentMethod =
                    PaymentMethod.valueOf(
                            method.toUpperCase(Locale.ROOT));

            stream = stream.filter(payment ->
                    payment.paymentMethod() == paymentMethod);
        }

        double minAmount = doubleParameter(
                request, "minAmount", 0);

        double maxAmount = doubleParameter(
                request, "maxAmount", Double.MAX_VALUE);

        if (minAmount < 0 || maxAmount < minAmount) {
            throw new ApiException(
                    400, "Invalid amount range");
        }

        stream = stream.filter(payment ->
                payment.amount() >= minAmount &&
                        payment.amount() <= maxAmount);

        LocalDate from = dateParameter(
                request, "from", LocalDate.MIN);

        LocalDate to = dateParameter(
                request, "to", LocalDate.MAX);

        if (to.isBefore(from)) {
            throw new ApiException(
                    400, "Invalid date range");
        }

        stream = stream.filter(payment ->
                !payment.paymentDate().isBefore(from) &&
                        !payment.paymentDate().isAfter(to));

        int limit = intParameter(
                request, "limit", Integer.MAX_VALUE);

        int offset = intParameter(request, "offset", 0);

        if (limit <= 0 || offset < 0) {
            throw new ApiException(
                    400, "Invalid pagination parameters");
        }

        List<Payment> result = stream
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

        Payment payment = json.readValid(
                request, Payment.class);

        repository.add(payment);

        response.setHeader(
                "Location",
                request.getContextPath()
                        + "/api/payments/"
                        + repository.identityOf(payment));

        json.write(response, 201, payment);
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

        Payment payment = json.readValid(
                request, Payment.class);

        if (!identity.equals(repository.identityOf(payment))) {
            throw new ApiException(
                    400, "Identity mismatch");
        }

        if (!repository.replace(payment)) {
            throw new ApiException(
                    404, "Payment not found");
        }

        json.write(response, 200, payment);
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
                    404, "Payment not found");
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

    private double doubleParameter(
            HttpServletRequest request,
            String name,
            double defaultValue) {

        String value = request.getParameter(name);

        if (value == null) {
            return defaultValue;
        }

        try {
            double result = Double.parseDouble(value);

            if (!Double.isFinite(result)) {
                throw new NumberFormatException();
            }

            return result;

        } catch (NumberFormatException e) {
            throw new ApiException(
                    400, "Invalid parameter: " + name);
        }
    }

    private LocalDate dateParameter(
            HttpServletRequest request,
            String name,
            LocalDate defaultValue) {

        String value = request.getParameter(name);

        if (value == null) {
            return defaultValue;
        }

        try {
            return LocalDate.parse(value);

        } catch (java.time.format.DateTimeParseException e) {
            throw new ApiException(
                    400, "Invalid date parameter: " + name);
        }
    }

    private void validateParameters(
            HttpServletRequest request) {

        Set<String> allowed = Set.of(
                "sort", "order", "method",
                "minAmount", "maxAmount",
                "from", "to", "limit", "offset");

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