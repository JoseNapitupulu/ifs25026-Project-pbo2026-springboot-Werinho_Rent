package org.delcom.dengkelog;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.delcom.dengkelog.adapter.repository.InMemoryUserRepository;
import org.delcom.dengkelog.adapter.storage.FileStorage;
import org.delcom.dengkelog.config.AppConfig;
import org.delcom.dengkelog.domain.entity.Role;
import org.delcom.dengkelog.domain.entity.User;
import org.delcom.dengkelog.domain.exception.DomainException;
import org.delcom.dengkelog.domain.exception.EntityNotFoundException;
import org.delcom.dengkelog.domain.exception.ValidationException;
import org.delcom.dengkelog.framework.web.LoginController;
import org.delcom.dengkelog.framework.web.UploadController;
import org.delcom.dengkelog.usecase.AuthUseCase;
import org.delcom.dengkelog.usecase.UserUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pengujian composition root, DotEnv, FileStorage, UploadController, dan UserUseCase.
 */
class AppTest {

    @Test
    void wiresCoreComponentsWithH2(@TempDir Path tempDir) throws Exception {
        DataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:dengke_app_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1", "sa", "");
        AppConfig config = new AppConfig();

        var userRepository = config.userRepository(dataSource);
        var tangkapanRepository = config.tangkapanRepository(dataSource);
        var aiService = config.tangkapanAiService("http://localhost:9", "key", "model");

        var authUseCase = config.authUseCase(userRepository);
        var userUseCase = config.userUseCase(userRepository);
        var tangkapanUseCase = config.tangkapanUseCase(tangkapanRepository);
        var tangkapanAiUseCase = config.tangkapanAiUseCase(aiService, tangkapanUseCase);

        assertNotNull(userRepository);
        assertNotNull(tangkapanRepository);
        assertNotNull(aiService);
        assertNotNull(authUseCase);
        assertNotNull(userUseCase);
        assertNotNull(tangkapanUseCase);
        assertNotNull(tangkapanAiUseCase);
        assertNotNull(config.tangkapanPresenter());
        assertNotNull(config.fileStorage(tempDir.resolve("uploads").toString()));

        var runner = config.seedRootAdmin(authUseCase, "admin", "admin");
        runner.run(null);
        assertTrue(userRepository.findByUsername("admin").isPresent());

        var webConfigurer = config.uploadResourceConfigurer(tempDir.toString());
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        ResourceHandlerRegistration registration = mock(ResourceHandlerRegistration.class);
        when(registry.addResourceHandler("/uploads/**")).thenReturn(registration);
        when(registration.addResourceLocations(any(String[].class))).thenReturn(registration);
        webConfigurer.addResourceHandlers(registry);
        config.uploadResourceConfigurer(tempDir.resolve("not-created-yet").toString())
                .addResourceHandlers(registry);
        verify(registry, org.mockito.Mockito.times(2)).addResourceHandler("/uploads/**");
    }

    @Test
    void appMainLoadsDotEnvAndStartsSpringApplication() {
        assertNotNull(new App());
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(App.class, new String[0])).thenReturn(null);
            App.main(new String[0]);
            mocked.verify(() -> SpringApplication.run(App.class, new String[0]));
        }
    }

    @Test
    void dotEnvLoadsKeyValuePairsAndIgnoresComments(@TempDir Path tempDir) throws Exception {
        DotEnv.load(tempDir.resolve("nonexistent.env"));

        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, """
                # komentar
                
                INVALID_LINE
                PATH=should_not_override
                DENGKE_TEST_A=alpha
                DENGKE_TEST_B="quoted"
                DENGKE_TEST_C='single'
                DENGKE_TEST_D="unclosed
                DENGKE_TEST_E='unclosed
                """);
        DotEnv.load(envFile);
        assertEquals("alpha", System.getProperty("DENGKE_TEST_A"));
        assertEquals("quoted", System.getProperty("DENGKE_TEST_B"));
        assertEquals("single", System.getProperty("DENGKE_TEST_C"));

        assertThrows(IllegalStateException.class, () -> DotEnv.load(tempDir));
    }

    @Test
    void fileStorageAndUploadControllerWork(@TempDir Path tempDir) throws Exception {
        FileStorage storage = new FileStorage(tempDir.toString());

        String storedPng = storage.store("ikan.PNG",
                new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8)));
        assertTrue(storedPng.endsWith(".png"));

        String noExt = storage.newName("noext");
        assertTrue(!noExt.contains("."));
        assertNotNull(storage.newName(null));

        try (OutputStream out = storage.openOutputStream("stream.txt")) {
            out.write("ok".getBytes(StandardCharsets.UTF_8));
        }
        assertTrue(Files.exists(storage.resolve("stream.txt")));
        assertThrows(IllegalArgumentException.class, () -> storage.resolve("../escape.txt"));

        UploadController controller = new UploadController(storage);
        assertEquals(HttpStatus.OK, controller.serveUpload(storedPng).getStatusCode());
        String storedUnknown = storage.store("data.unknownextxyz",
                new ByteArrayInputStream("bin".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.OK, controller.serveUpload(storedUnknown).getStatusCode());
        Files.createDirectories(tempDir.resolve("subdir"));
        assertEquals(HttpStatus.NOT_FOUND, controller.serveUpload("subdir").getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.serveUpload("missing.png").getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.serveUpload("../escape.txt").getStatusCode());

        Path blockingFile = Files.writeString(tempDir.resolve("blocking-file"), "x");
        assertThrows(UncheckedIOException.class, () -> new FileStorage(blockingFile.toString()));
    }

    @Test
    void userUseCaseCrudAndValidations() throws Exception {
        InMemoryUserRepository repo = new InMemoryUserRepository();
        User saved = repo.save(new User(0, "toba", "hash", "Pemancing Toba", Role.USER, null));
        UserUseCase useCase = new UserUseCase(repo);

        assertEquals(1, useCase.listUsers().size());
        assertEquals("Pemancing Toba", useCase.getUser(saved.id()).fullName());
        assertThrows(EntityNotFoundException.class, () -> useCase.getUser(999));

        assertEquals("Nama Baru", useCase.updateFullName(saved.id(), " Nama Baru ").fullName());
        assertThrows(ValidationException.class, () -> useCase.updateFullName(saved.id(), " "));
        assertThrows(ValidationException.class, () -> useCase.updateFullName(saved.id(), null));

        assertNotNull(useCase.updatePassword(saved.id(), "baru12345").passwordHash());
        assertThrows(ValidationException.class, () -> useCase.updatePassword(saved.id(), "pendek"));
        assertThrows(ValidationException.class, () -> useCase.updatePassword(saved.id(), ""));
        assertThrows(ValidationException.class, () -> useCase.updatePassword(saved.id(), null));

        assertEquals("foto.jpg", useCase.updatePhoto(saved.id(), "foto.jpg").photoPath());
        assertNotNull(new DomainException("msg", new RuntimeException("cause")).getCause());
    }

    @Test
    void loginControllerRendersStaticHtmlAndHandlesLogin() throws Exception {
        InMemoryUserRepository repo = new InMemoryUserRepository();
        AuthUseCase authUseCase = new AuthUseCase(repo);
        authUseCase.ensureRootAdmin("admin", "secret");
        LoginController controller = new LoginController(authUseCase);

        var page = controller.loginPage();
        assertEquals(HttpStatus.OK, page.getStatusCode());
        assertTrue(page.getBody().contains("<html lang=\"id\">"));
        assertTrue(page.getBody().contains("<main>"));
        assertTrue(page.getBody().contains("id=\"login-username\""));

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(true)).thenReturn(session);

        var failed = controller.submitLogin("admin", "salah", request, response);
        assertEquals(HttpStatus.OK, failed.getStatusCode());
        assertTrue(failed.getBody().contains("role=\"alert\""));

        var success = controller.submitLogin("admin", "secret", request, response);
        assertEquals(HttpStatus.FOUND, success.getStatusCode());
        assertEquals("/", success.getHeaders().getLocation().toString());
        verify(response).addCookie(any(Cookie.class));
    }
}
