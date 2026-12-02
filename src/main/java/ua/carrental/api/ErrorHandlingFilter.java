package ua.carrental.api;

import ua.carrental.exception.DuplicateIdentityException;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class ErrorHandlingFilter implements Filter {

    private static final Logger logger =
            LoggerFactory.getLogger(ErrorHandlingFilter.class);

    private final JsonSupport json;

    public ErrorHandlingFilter(JsonSupport json) {
        this.json = json;
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        try {
            chain.doFilter(request, response);

        } catch (ApiException e) {

            writeError(httpResponse, e.getStatus(),
                    e.getMessage(), e.getViolations());

        } catch (DuplicateIdentityException e) {

            writeError(httpResponse, 409,
                    e.getMessage(), List.of());

        } catch (IllegalArgumentException e) {

            writeError(httpResponse, 400,
                    e.getMessage(), List.of());

        } catch (Exception e) {

            logger.error("Internal server error", e);

            writeError(httpResponse, 500,
                    "Internal server error", List.of());
        }
    }

    private void writeError(HttpServletResponse response,
                            int status,
                            String message,
                            List<FieldViolation> violations)
            throws IOException {

        if (response.isCommitted()) {
            return;
        }

        response.resetBuffer();

        ApiError error = new ApiError(
                status, message, violations);

        json.write(response, status, error);
    }
}