package com.techlearning.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class AbstractSchedulerIntegrationTest {

    // Quartz uses its own DB for job store — use a second MS SQL or H2
    @Container
    static final MSSQLServerContainer<?> QUARTZ_DB_CONTAINER =
            new MSSQLServerContainer<>(DockerImageName.parse("mcr.microsoft.com/mssql/server:2022-latest"))
                    .acceptLicense()
                    .withPassword("YourStrong@Password123");
                    //.withInitScript("sql/init-quartz.sql"); // Quartz DDL scripts

//    @Container
//    static final PostgreSQLContainer<?> QUARTZ_DB_CONTAINER = new PostgreSQLContainer<>(
//            "postgres:16-alpine")
//            .withDatabaseName("testdb")
//            .withUsername("testuser")
//            .withPassword("testpass")
//            .withExposedPorts(5432)
//            //.withInitScript("sql/init-quartz.sql") // Quartz DDL scripts
//            .withReuse(false);  // Always start fresh

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Quartz job store DB
        registry.add("spring.quartz.properties.org.quartz.dataSource.quartzDS.URL",
                QUARTZ_DB_CONTAINER::getJdbcUrl);
        registry.add("spring.quartz.properties.org.quartz.dataSource.quartzDS.user",
                QUARTZ_DB_CONTAINER::getUsername);
        registry.add("spring.quartz.properties.org.quartz.dataSource.quartzDS.password",
                QUARTZ_DB_CONTAINER::getPassword);

    }
}
