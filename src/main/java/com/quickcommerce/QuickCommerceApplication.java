package com.quickcommerce;

/*
 * ============================================================
 * QuickCommerceApplication.java — The Main Entry Point
 * ============================================================
 *
 * WHAT DOES THIS FILE DO?
 * This is the STARTING POINT of your entire Spring Boot application.
 * When you click "Run" in IntelliJ, this is the file that gets executed.
 *
 * HOW DOES IT WORK?
 * The main() method calls SpringApplication.run() which:
 *   1. Creates the Spring IoC (Inversion of Control) container
 *   2. Scans all packages for @Component, @Service, @Repository, @Controller classes
 *   3. Creates instances (beans) of all those classes
 *   4. Wires them together (dependency injection)
 *   5. Starts the embedded Tomcat web server
 *   6. Your app is now ready to serve HTTP requests!
 *
 * ANNOTATION EXPLAINED:
 * @SpringBootApplication is a COMBO annotation that includes:
 *   - @Configuration: Marks this class as a source of bean definitions
 *   - @EnableAutoConfiguration: Tells Spring Boot to auto-configure beans
 *     based on the dependencies in pom.xml (e.g., if you have spring-boot-starter-web,
 *     it auto-configures a web server)
 *   - @ComponentScan: Tells Spring to scan this package and all sub-packages
 *     for classes annotated with @Component, @Service, @Repository, @Controller
 *
 * ============================================================
 */

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class QuickCommerceApplication {

    public static void main(String[] args) {
        // This single line does ALL the magic:
        // - Sets up the Spring context
        // - Auto-configures everything
        // - Starts the embedded Tomcat server on port 8080
        SpringApplication.run(QuickCommerceApplication.class, args);
    }
}
