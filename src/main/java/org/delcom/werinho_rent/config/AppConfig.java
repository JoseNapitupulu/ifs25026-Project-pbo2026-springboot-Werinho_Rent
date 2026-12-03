package org.delcom.werinho_rent.config;

import org.delcom.werinho_rent.adapter.ai.OpenAiRentalService;
import org.delcom.werinho_rent.adapter.presenter.RentalPresenter;
import org.delcom.werinho_rent.adapter.repository.JdbcRentalRepository;
import org.delcom.werinho_rent.adapter.repository.JdbcUserRepository;
import org.delcom.werinho_rent.adapter.repository.JdbcVehicleRepository;
import org.delcom.werinho_rent.adapter.repository.SchemaInitializer;
import org.delcom.werinho_rent.adapter.storage.FileStorage;
import org.delcom.werinho_rent.domain.repository.IRentalAiService;
import org.delcom.werinho_rent.domain.repository.IRentalRepository;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.domain.repository.IVehicleRepository;
import org.delcom.werinho_rent.usecase.AuthUseCase;
import org.delcom.werinho_rent.usecase.RentalAiUseCase;
import org.delcom.werinho_rent.usecase.RentalUseCase;
import org.delcom.werinho_rent.usecase.UserUseCase;
import org.delcom.werinho_rent.usecase.VehicleUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.nio.file.Path;

/**
 * Composition root: wiring bean (bukan new tersebar di view).
 */
@Configuration
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public IVehicleRepository vehicleRepository(DataSource dataSource) {
        return new JdbcVehicleRepository(dataSource);
    }

    @Bean
    public IRentalRepository rentalRepository(DataSource dataSource) {
        return new JdbcRentalRepository(dataSource);
    }

    @Bean
    public IRentalAiService rentalAiService(
            @Value("${OPENAI_ENDPOINT:https://delcom.org/api/v1}") String endpoint,
            @Value("${OPENAI_KEY:key}") String key,
            @Value("${OPENAI_MODEL:nama-model}") String model) {
        return new OpenAiRentalService(endpoint, key, model);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository) {
        return new UserUseCase(userRepository);
    }

    @Bean
    public VehicleUseCase vehicleUseCase(IVehicleRepository vehicleRepository) {
        return new VehicleUseCase(vehicleRepository);
    }

    @Bean
    public RentalUseCase rentalUseCase(IRentalRepository rentalRepository,
                                       IVehicleRepository vehicleRepository) {
        return new RentalUseCase(rentalRepository, vehicleRepository);
    }

    @Bean
    public RentalAiUseCase rentalAiUseCase(IRentalAiService rentalAiService,
                                           IVehicleRepository vehicleRepository,
                                           RentalUseCase rentalUseCase) {
        return new RentalAiUseCase(rentalAiService, vehicleRepository, rentalUseCase);
    }

    @Bean
    public RentalPresenter rentalPresenter() {
        return new RentalPresenter();
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username}") String rootUsername,
            @Value("${app.root-password}") String rootPassword) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Bean
    public WebMvcConfigurer uploadResourceConfigurer(
            @Value("${app.upload-dir}") String uploadDir) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String location = Path.of(uploadDir).toAbsolutePath().toUri().toString();
                registry.addResourceHandler("/uploads/**").addResourceLocations(location);
            }
        };
    }
}
