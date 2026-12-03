package ua.carrental.api;

import ua.carrental.repository.CarRepository;
import ua.carrental.repository.PaymentRepository;

import jakarta.servlet.DispatcherType;
import jakarta.validation.Validator;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.ee10.servlet.FilterHolder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumSet;

public class ApiServer {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiServer.class);

    private final Server server;
    private final ServerConnector connector;

    public ApiServer(int port,
                     CarRepository cars,
                     PaymentRepository payments,
                     Validator validator) {

        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Invalid server port");
        }

        server = new Server();

        connector = new ServerConnector(server);
        connector.setHost("localhost");
        connector.setPort(port);

        server.addConnector(connector);

        JsonSupport json = new JsonSupport(validator);

        ServletContextHandler context =
                new ServletContextHandler();

        context.setContextPath("/");

        context.addFilter(
                new FilterHolder(new RequestLoggingFilter()),
                "/*",
                EnumSet.of(DispatcherType.REQUEST)
        );

        context.addFilter(
                new FilterHolder(new ErrorHandlingFilter(json)),
                "/*",
                EnumSet.of(DispatcherType.REQUEST)
        );

        context.addServlet(
                new ServletHolder(new CarServlet(cars, json)),
                "/api/cars/*"
        );

        context.addServlet(
                new ServletHolder(new PaymentServlet(payments, json)),
                "/api/payments/*"
        );

        server.setHandler(context);
    }

    public void start() throws Exception {
        server.start();

        logger.info("Server started on port {}", port());
    }

    public void stop() throws Exception {
        server.stop();

        logger.info("Server stopped");
    }

    public int port() {
        return connector.getLocalPort();
    }

    public void join() throws InterruptedException {
        server.join();
    }
}