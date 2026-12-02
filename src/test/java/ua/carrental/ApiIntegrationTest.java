package ua.carrental;

import ua.carrental.api.ApiServer;
import ua.carrental.model.*;
import ua.carrental.repository.*;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

class ApiIntegrationTest {

    private ApiServer server;
    private ValidatorFactory factory;
    private CarRepository cars;
    private PaymentRepository payments;
    private HttpClient client;
    private String baseUrl;

    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        cars = new CarRepository();
        payments = new PaymentRepository();

        cars.add(Car.of(
                "CE1001AA", "Toyota Corolla",
                2020, 65000, CarStatus.AVAILABLE));

        cars.add(Car.of(
                "CE1002AA", "BMW X5",
                2023, 30000, CarStatus.RENTED));

        cars.add(Car.of(
                "CE1003AA", "Audi A4",
                2019, 85000, CarStatus.AVAILABLE));

        Customer customer = new Customer(
                "DL123456", "Ivan", "Petrenko",
                LocalDate.of(1995, 5, 12));

        Branch branch = new Branch(
                "Central Branch", "Chernivtsi");

        LocalDate start = LocalDate.of(2025, 1, 1);

        Rental rental = new Rental(
                cars.findByIdentity("CE1001AA").orElseThrow(),
                customer, branch, start, start.plusDays(5));

        payments.add(new Payment(
                "P001", rental, 1000.20,
                start, PaymentMethod.CASH));

        payments.add(new Payment(
                "P002", rental, 2000.70,
                start.plusDays(1), PaymentMethod.CREDIT_CARD));

        factory = Validation.buildDefaultValidatorFactory();

        server = new ApiServer(
                0, cars, payments, factory.getValidator());

        server.start();

        baseUrl = "http://localhost:" + server.port();

        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() throws Exception {
        try {
            if (server != null) {
                server.stop();
            }
        } finally {
            if (factory != null) {
                factory.close();
            }
        }
    }

    private HttpRequest request(
            String method, String path,
            String body, String contentType) {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path));

        if (contentType != null) {
            builder.header("Content-Type", contentType);
        }

        if (body == null) {
            builder.method(
                    method,
                    HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(
                            body, StandardCharsets.UTF_8));
        }

        return builder.build();
    }

    private HttpResponse<String> send(
            String method, String path,
            String body, String contentType) throws Exception {

        return client.send(
                request(method, path, body, contentType),
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8));
    }

    private HttpResponse<String> get(String path)
            throws Exception {

        return send("GET", path, null, null);
    }

    private String carJson(String plate, String model) {
        return """
                {
                    "licensePlate": "%s",
                    "model": "%s",
                    "year": 2022,
                    "mileage": 40000,
                    "status": "AVAILABLE"
                }
                """.formatted(plate, model);
    }

    private String paymentJson(
            String id, double amount, String date) {

        return """
                {
                    "paymentId": "%s",
                    "rental": {
                        "car": {
                            "licensePlate": "CE1001AA",
                            "model": "Toyota Corolla",
                            "year": 2020,
                            "mileage": 65000,
                            "status": "AVAILABLE"
                        },
                        "customer": {
                            "driverLicense": "DL123456",
                            "firstName": "Ivan",
                            "lastName": "Petrenko",
                            "birthDate": "1995-05-12"
                        },
                        "branch": {
                            "name": "Central Branch",
                            "location": "Chernivtsi"
                        },
                        "startDate": "2025-01-01",
                        "endDate": "2025-01-06"
                    },
                    "amount": %s,
                    "paymentDate": "%s",
                    "paymentMethod": "CASH"
                }
                """.formatted(id, Double.toString(amount), date);
    }

    @Test
    @DisplayName("Get all cars")
    void getAllCars() throws Exception {
        var response = get("/api/cars");

        assertEquals(200, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertTrue(body.isArray());
        assertEquals(3, body.size());

        assertTrue(response.headers()
                .firstValue("Content-Type")
                .orElse("")
                .contains("application/json"));
    }

    @Test
    @DisplayName("Get car by identity")
    void getCarByIdentity() throws Exception {
        var response = get("/api/cars/CE1001AA");

        assertEquals(200, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertEquals("Toyota Corolla",
                body.get("model").asText());
    }

    @Test
    @DisplayName("Create car and return Location")
    void createCar() throws Exception {
        var response = send(
                "POST", "/api/cars",
                carJson("CE1004AA", "Skoda Octavia"),
                "application/json");

        assertEquals(201, response.statusCode());

        assertEquals("/api/cars/CE1004AA",
                response.headers()
                        .firstValue("Location")
                        .orElseThrow());

        assertEquals(4, cars.size());
    }

    @Test
    @DisplayName("Update existing car")
    void updateCar() throws Exception {
        var response = send(
                "PUT", "/api/cars/CE1001AA",
                carJson("CE1001AA", "Toyota Camry"),
                "application/json");

        assertEquals(200, response.statusCode());

        assertEquals("Toyota Camry",
                cars.findByIdentity("CE1001AA")
                        .orElseThrow().getModel());
    }

    @Test
    @DisplayName("Delete existing car")
    void deleteCar() throws Exception {
        var response = send(
                "DELETE", "/api/cars/CE1001AA",
                null, null);

        assertEquals(204, response.statusCode());
        assertTrue(response.body().isEmpty());

        assertEquals(2, cars.size());

        assertEquals(404,
                get("/api/cars/CE1001AA").statusCode());
    }

    @Test
    @DisplayName("Unknown car returns 404")
    void carNotFound() throws Exception {
        var response = get("/api/cars/CE9999AA");

        assertEquals(404, response.statusCode());

        assertEquals(404, mapper.readTree(response.body())
                .get("status").asInt());
    }

    @Test
    @DisplayName("Duplicate car returns 409")
    void duplicateCar() throws Exception {
        var response = send(
                "POST", "/api/cars",
                carJson("CE1001AA", "Toyota Corolla"),
                "application/json");

        assertEquals(409, response.statusCode());
        assertEquals(3, cars.size());
    }

    @Test
    @DisplayName("Invalid car returns validation errors")
    void invalidCar() throws Exception {
        String body = """
                {
                    "licensePlate": "CE1004AA",
                    "model": "",
                    "year": 1800,
                    "mileage": -100,
                    "status": null
                }
                """;

        var response = send(
                "POST", "/api/cars",
                body, "application/json");

        assertEquals(400, response.statusCode());

        JsonNode error = mapper.readTree(response.body());

        assertTrue(error.get("violations").isArray());
        assertTrue(error.get("violations").size() >= 3);

        assertEquals(3, cars.size());
    }

    @Test
    @DisplayName("Broken JSON returns 400")
    void brokenJson() throws Exception {
        var response = send(
                "POST", "/api/cars",
                "{\"licensePlate\":",
                "application/json");

        assertEquals(400, response.statusCode());
    }

    @Test
    @DisplayName("Unsupported content type returns 415")
    void unsupportedContentType() throws Exception {
        var response = send(
                "POST", "/api/cars",
                carJson("CE1004AA", "Skoda Octavia"),
                "text/plain");

        assertEquals(415, response.statusCode());
    }

    @Test
    @DisplayName("Unsupported HTTP method returns 405")
    void unsupportedMethod() throws Exception {
        var response = send(
                "PATCH", "/api/cars/CE1001AA",
                null, null);

        assertEquals(405, response.statusCode());
    }

    @Test
    @DisplayName("Different identities return 400")
    void identityMismatch() throws Exception {
        var response = send(
                "PUT", "/api/cars/CE1001AA",
                carJson("CE1004AA", "Toyota Camry"),
                "application/json");

        assertEquals(400, response.statusCode());
    }

    @Test
    @DisplayName("Cars sorted by year descending")
    void sortCars() throws Exception {
        var response = get(
                "/api/cars?sort=year&order=desc");

        assertEquals(200, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertEquals(2023, body.get(0).get("year").asInt());
        assertEquals(2020, body.get(1).get("year").asInt());
        assertEquals(2019, body.get(2).get("year").asInt());
    }

    @Test
    @DisplayName("Filter cars by model and status")
    void filterCars() throws Exception {
        var response = get(
                "/api/cars?model=toyota&status=AVAILABLE");

        assertEquals(200, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertEquals(1, body.size());

        assertEquals("CE1001AA",
                body.get(0).get("licensePlate").asText());
    }

    @Test
    @DisplayName("Car pagination")
    void pagination() throws Exception {
        var response = get(
                "/api/cars?sort=identity&limit=1&offset=1");

        assertEquals(200, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertEquals(1, body.size());

        assertEquals("CE1002AA",
                body.get(0).get("licensePlate").asText());
    }

    @Test
    @DisplayName("Invalid query parameters return 400")
    void invalidParameters() throws Exception {
        assertEquals(400,
                get("/api/cars?limit=-1").statusCode());

        assertEquals(400,
                get("/api/cars?sort=unknown").statusCode());

        assertEquals(400,
                get("/api/cars?offset=abc").statusCode());

        assertEquals(400,
                get("/api/cars?unknown=1").statusCode());
    }

    @Test
    @DisplayName("Cyrillic text is preserved")
    void cyrillicText() throws Exception {
        var response = send(
                "POST", "/api/cars",
                carJson("CE1004AA", "Тестовий автомобіль"),
                "application/json");

        assertEquals(201, response.statusCode());

        var result = get("/api/cars/CE1004AA");

        assertEquals(200, result.statusCode());

        assertEquals("Тестовий автомобіль",
                mapper.readTree(result.body())
                        .get("model").asText());
    }

    @Test
    @DisplayName("Parallel POST requests with equal identity")
    void parallelPosts() {
        String body = carJson(
                "CE1004AA", "Skoda Octavia");

        var first = client.sendAsync(
                request("POST", "/api/cars",
                        body, "application/json"),
                HttpResponse.BodyHandlers.ofString());

        var second = client.sendAsync(
                request("POST", "/api/cars",
                        body, "application/json"),
                HttpResponse.BodyHandlers.ofString());

        CompletableFuture.allOf(first, second).join();

        List<Integer> statuses = List.of(
                first.join().statusCode(),
                second.join().statusCode()
        ).stream().sorted().toList();

        assertEquals(List.of(201, 409), statuses);
        assertEquals(4, cars.size());
    }

    @Test
    @DisplayName("Car statistics")
    void carStatistics() throws Exception {
        var response = get("/api/cars/statistics");

        assertEquals(200, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertEquals(2, body.get("AVAILABLE").asInt());
        assertEquals(1, body.get("RENTED").asInt());
    }

    @Test
    @DisplayName("Get all payments")
    void getAllPayments() throws Exception {
        var response = get("/api/payments");

        assertEquals(200, response.statusCode());

        assertEquals(2,
                mapper.readTree(response.body()).size());
    }

    @Test
    @DisplayName("Get payment by identity")
    void getPayment() throws Exception {
        var response = get("/api/payments/P001");

        assertEquals(200, response.statusCode());

        assertEquals(1000.20,
                mapper.readTree(response.body())
                        .get("amount").asDouble(), 0.001);
    }

    @Test
    @DisplayName("Create payment")
    void createPayment() throws Exception {
        var response = send(
                "POST", "/api/payments",
                paymentJson("P003", 1500.50, "2025-01-02"),
                "application/json");

        assertEquals(201, response.statusCode());

        assertEquals("/api/payments/P003",
                response.headers()
                        .firstValue("Location")
                        .orElseThrow());

        assertEquals(3, payments.size());
    }

    @Test
    @DisplayName("Update payment")
    void updatePayment() throws Exception {
        var response = send(
                "PUT", "/api/payments/P001",
                paymentJson("P001", 2500.50, "2025-01-02"),
                "application/json");

        assertEquals(200, response.statusCode());

        assertEquals(2500.50,
                payments.findByIdentity("P001")
                        .orElseThrow().amount(), 0.001);
    }

    @Test
    @DisplayName("Delete payment")
    void deletePayment() throws Exception {
        var response = send(
                "DELETE", "/api/payments/P001",
                null, null);

        assertEquals(204, response.statusCode());
        assertEquals(1, payments.size());

        assertEquals(404,
                get("/api/payments/P001").statusCode());
    }

    @Test
    @DisplayName("Custom payment date validation")
    void invalidPaymentDate() throws Exception {
        var response = send(
                "POST", "/api/payments",
                paymentJson("P003", 1500, "2024-12-31"),
                "application/json");

        assertEquals(400, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertFalse(body.get("violations").isEmpty());
        assertEquals(2, payments.size());
    }

    @Test
    @DisplayName("Payment sorting and filtering")
    void filterPayments() throws Exception {
        var sorted = get(
                "/api/payments?sort=amount&order=desc");

        assertEquals(200, sorted.statusCode());

        JsonNode body = mapper.readTree(sorted.body());

        assertEquals("P002",
                body.get(0).get("paymentId").asText());

        var filtered = get(
                "/api/payments?method=CASH&minAmount=500&maxAmount=1500");

        assertEquals(200, filtered.statusCode());

        JsonNode result = mapper.readTree(filtered.body());

        assertEquals(1, result.size());

        assertEquals("P001",
                result.get(0).get("paymentId").asText());
    }

    @Test
    @DisplayName("Payment statistics")
    void paymentStatistics() throws Exception {
        var response = get("/api/payments/statistics");

        assertEquals(200, response.statusCode());

        JsonNode body = mapper.readTree(response.body());

        assertEquals(2, body.get("count").asInt());

        assertEquals(3000.90,
                body.get("totalAmount").asDouble(), 0.001);

        assertEquals(1,
                body.get("byMethod").get("CASH").asInt());
    }
}