package ua.carrental.api;

import ua.carrental.storage.JacksonConfig;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.validation.Validator;

import java.io.IOException;
import java.util.List;

public class JsonSupport {

    private final ObjectMapper mapper;
    private final Validator validator;

    public JsonSupport(Validator validator) {
        this.validator = validator;
        this.mapper = JacksonConfig.jsonMapper();
    }

    public <T> T readValid(HttpServletRequest request,
                           Class<T> type) throws IOException {

        String contentType = request.getContentType();

        if (contentType == null ||
                !contentType.split(";", 2)[0].trim()
                        .equalsIgnoreCase("application/json")) {

            throw new ApiException(
                    415, "Content-Type must be application/json");
        }

        T item;

        try {
            item = mapper.readValue(
                    request.getInputStream(), type);

        } catch (IOException e) {

            throw new ApiException(
                    400, "Invalid JSON request body");
        }

        if (item == null) {
            throw new ApiException(
                    400, "Request body must not be null");
        }

        List<FieldViolation> violations = validator
                .validate(item)
                .stream()
                .map(v -> new FieldViolation(
                        v.getPropertyPath().toString(),
                        v.getMessage()))
                .toList();

        if (!violations.isEmpty()) {

            throw new ApiException(
                    400, "Validation failed", violations);
        }

        return item;
    }

    public void write(HttpServletResponse response,
                      int status,
                      Object data) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        mapper.writeValue(response.getOutputStream(), data);
    }
}