package com.library.library_system;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
/** Basic smoke test verifying that the Spring application context loads successfully with all beans, Flyway migrations, and Testcontainers PostgreSQL. */
class LibrarySystemApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void shouldStartWithAllBeansLoaded() {
		// Application starts successfully with all beans and Flyway migrations
	}

}