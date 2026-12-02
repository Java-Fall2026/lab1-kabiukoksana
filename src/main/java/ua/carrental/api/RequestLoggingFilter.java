package ua.carrental.api;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class RequestLoggingFilter implements Filter {

    private static final Logger logger =
            LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        long start = System.nanoTime();

        try {
            chain.doFilter(request, response);

        } finally {

            double duration =
                    (System.nanoTime() - start) / 1000000.0;

            int status = httpResponse.getStatus();

            String method = httpRequest.getMethod();
            String path = httpRequest.getRequestURI();

            String time = String.format(
                    java.util.Locale.ROOT, "%.2f", duration);

            if (status >= 500) {

                logger.error("{} {} -> {} ({} ms)",
                        method, path, status, time);

            } else if (status >= 400) {

                logger.warn("{} {} -> {} ({} ms)",
                        method, path, status, time);

            } else {

                logger.info("{} {} -> {} ({} ms)",
                        method, path, status, time);
            }
        }
    }
}