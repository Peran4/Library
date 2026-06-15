package com.library.library_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Spring Boot entry point. @SpringBootApplication enables auto-configuration, component scanning, and JPA repositories. @EnableScheduling activates the @Scheduled methods in BorrowScheduler. The application starts an embedded Tomcat server with REST API, JWT security, PostgreSQL database (via Flyway migrations), and email notifications. */
@EnableScheduling
@SpringBootApplication
public class LibrarySystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(LibrarySystemApplication.class, args);
	}

}
