package org.delcom.werinho_rent.config;

import org.delcom.werinho_rent.adapter.ai.OpenAiTangkapanService;
import org.delcom.werinho_rent.adapter.presenter.TangkapanPresenter;
import org.delcom.werinho_rent.adapter.repository.JdbcTangkapanRepository;
import org.delcom.werinho_rent.adapter.repository.JdbcUserRepository;
import org.delcom.werinho_rent.adapter.repository.SchemaInitializer;
import org.delcom.werinho_rent.adapter.storage.FileStorage;
import org.delcom.werinho_rent.domain.repository.ITangkapanAiService;
import org.delcom.werinho_rent.domain.repository.ITangkapanRepository;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.usecase.AuthUseCase;
import org.delcom.werinho_rent.usecase.TangkapanAiUseCase;
import org.delcom.werinho_rent.usecase.TangkapanUseCase;
import org.delcom.werinho_rent.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.nio.file.Path;

/**
 * Composition root: wiring seluruh bean DengkeLog.
 */
@Configuration
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public ITangkapanRepository tangkapanRepository(DataSource dataSource) {
        return new JdbcTangkapanRepository(dataSource);
    }

    @Bean
    public ITangkapanAiService tangkapanAiService(
            @Value("${OPENAI_ENDPOINT:https://delcom.org/api/v1}") String endpoint,
            @Value("${OPENAI_KEY:key}") String key,
            @Value("${OPENAI_MODEL:nama-model}") String model) {
        return new OpenAiTangkapanService(endpoint, key, model);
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
    public TangkapanUseCase tangkapanUseCase(ITangkapanRepository tangkapanRepository) {
        return new TangkapanUseCase(tangkapanRepository);
    }

    @Bean
    public TangkapanAiUseCase tangkapanAiUseCase(ITangkapanAiService tangkapanAiService,
                                                 TangkapanUseCase tangkapanUseCase) {
        return new TangkapanAiUseCase(tangkapanAiService, tangkapanUseCase);
    }

    @Bean
    public TangkapanPresenter tangkapanPresenter() {
        return new TangkapanPresenter();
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
                if (!location.endsWith("/")) {
                    location = location + "/";
                }
                registry.addResourceHandler("/uploads/**").addResourceLocations(location);
            }
        };
    }
}
