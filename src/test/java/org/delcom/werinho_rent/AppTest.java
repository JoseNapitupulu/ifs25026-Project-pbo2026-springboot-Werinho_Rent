package org.delcom.werinho_rent;

import org.delcom.werinho_rent.config.AppConfig;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Smoke test: memastikan seluruh komponen inti bisa di-wire lewat composition root.
 */
class AppTest {

    @Test
    void wiresCoreComponentsWithH2() {
        DataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:werinho_app;DB_CLOSE_DELAY=-1", "sa", "");
        AppConfig config = new AppConfig();

        var userRepository = config.userRepository(dataSource);
        var vehicleRepository = config.vehicleRepository(dataSource);
        var rentalRepository = config.rentalRepository(dataSource);
        var aiService = config.rentalAiService("http://localhost:9", "key", "model");

        var authUseCase = config.authUseCase(userRepository);
        var userUseCase = config.userUseCase(userRepository);
        var vehicleUseCase = config.vehicleUseCase(vehicleRepository);
        var rentalUseCase = config.rentalUseCase(rentalRepository, vehicleRepository);
        var rentalAiUseCase = config.rentalAiUseCase(aiService, vehicleRepository, rentalUseCase);

        assertNotNull(userRepository);
        assertNotNull(vehicleRepository);
        assertNotNull(rentalRepository);
        assertNotNull(aiService);
        assertNotNull(authUseCase);
        assertNotNull(userUseCase);
        assertNotNull(vehicleUseCase);
        assertNotNull(rentalUseCase);
        assertNotNull(rentalAiUseCase);
        assertNotNull(config.rentalPresenter());
        assertNotNull(config.fileStorage(System.getProperty("java.io.tmpdir") + "/werinho-test"));
        assertNotNull(config.seedRootAdmin(authUseCase, "admin", "admin"));
        assertNotNull(config.uploadResourceConfigurer(System.getProperty("java.io.tmpdir")));
    }
}
