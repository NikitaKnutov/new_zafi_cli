package kg.addtech.brokersclient;

import kg.addtech.brokersclient.config.TestSessionConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.TestPropertySourceUtils;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base class for all integration tests.
 * <p>
 * - One shared static PostgreSQL container (started once per JVM)
 * - @Transactional: each test method rolls back — no data leaks between tests
 * - Flyway runs at context startup: CommonReference rows (currencies, statuses),
 * SecurityRole (ROLE_ADMIN, ROLE_CLIENT) are available. DO NOT insert them in
 *
 * &#064;BeforeEach  — it causes primary key conflicts.
 * <p>
 * Note: DynamicPropertySource is not available in Spring Boot 2.1.x (Spring 5.1).
 * We use ApplicationContextInitializer + TestPropertySourceUtils instead.
 * <p>
 * Note: @Testcontainers is intentionally NOT used here. With @Testcontainers on a
 * base class, JUnit 5 stops static @Container fields after EACH subclass finishes,
 * which kills the shared postgres container between test classes. Instead we start
 * the container manually in a static initializer; Testcontainers registers its own
 * JVM shutdown hook to stop it when the entire test suite finishes.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Import(TestSessionConfig.class)
@ContextConfiguration(initializers = AbstractIntegrationTest.DataSourceInitializer.class)
public abstract class AbstractIntegrationTest {

    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    // Start once for the entire JVM. Testcontainers' shutdown hook stops it on exit.
    static {
        postgres.start();
    }

    public static class DataSourceInitializer
            implements ApplicationContextInitializer<ConfigurableApplicationContext> {

        @Override
        public void initialize(ConfigurableApplicationContext applicationContext) {
            TestPropertySourceUtils.addInlinedPropertiesToEnvironment(
                    applicationContext,
                    "spring.datasource.url=" + postgres.getJdbcUrl(),
                    "spring.datasource.username=" + postgres.getUsername(),
                    "spring.datasource.password=" + postgres.getPassword()
            );
        }
    }
}
