package school.web;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import school.data.DemoDataGenerator;
import school.jdbc.DatabaseConfig;
import school.jdbc.SchemaCreator;

/** Prepares the program when Tomcat starts it and cleans up when Tomcat stops it. */
public class ApplicationListener implements ServletContextListener {
    private static final String CONFIG_FILE = "/WEB-INF/db.properties";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        loadDriver();
        RequestTransaction transaction = new RequestTransaction(loadConfig(context));
        WebServices services = WebServices.create(transaction);
        try {
            SchemaCreator.createTables(transaction.getConnection());
            if (services.teachers().getAll().isEmpty() && services.students().getAll().isEmpty()) {
                new DemoDataGenerator(services.teachers(), services.students(),
                        services.courses(), services.enrollments(),
                        services.marks()).generateDataBase();
            }
            transaction.commit();
        } finally {
            transaction.close();
        }
        services.saveTo(context);
        context.log("School Management System is ready");
    }

    /** Tomcat asks web applications to remove the drivers that they registered. */
    @Override
    public void contextDestroyed(ServletContextEvent event) {
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() == getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException exception) {
                    event.getServletContext().log("Cannot remove the driver", exception);
                }
            }
        }
    }

    /** Tomcat does not find drivers inside WEB-INF/lib by itself. */
    private void loadDriver() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("The PostgreSQL driver was not found", exception);
        }
    }

    /** Uses environment variables if they are set, otherwise the file packed into the war. */
    private DatabaseConfig loadConfig(ServletContext context) {
        if (System.getenv("DB_URL") != null) {
            return new DatabaseConfig(System.getenv("DB_URL"),
                    System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        }
        try (InputStream file = context.getResourceAsStream(CONFIG_FILE)) {
            if (file == null) {
                throw new IllegalStateException("db.properties was not found. Copy "
                        + "db.properties.example to db.properties, enter your password "
                        + "and build the war again.");
            }
            return DatabaseConfig.load(file);
        } catch (IOException exception) {
            throw new IllegalStateException(exception.getMessage(), exception);
        }
    }
}
