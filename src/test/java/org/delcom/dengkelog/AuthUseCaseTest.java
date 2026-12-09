package org.delcom.dengkelog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.dengkelog.adapter.repository.InMemoryUserRepository;
import org.delcom.dengkelog.domain.entity.Role;
import org.delcom.dengkelog.domain.entity.User;
import org.delcom.dengkelog.domain.exception.ValidationException;
import org.delcom.dengkelog.usecase.AuthUseCase;

class AuthUseCaseTest {

    private InMemoryUserRepository userRepository;
    private AuthUseCase authUseCase;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        authUseCase = new AuthUseCase(userRepository);
    }

    @Test
    void registerThenLogin() throws Exception {
        User registered = authUseCase.register("budi", "Budi Santoso", "rahasia123");
        assertEquals(Role.USER, registered.role());

        User loggedIn = authUseCase.login("budi", "rahasia123");
        assertEquals(registered.id(), loggedIn.id());
    }

    @Test
    void registerRejectsDuplicateUsername() throws Exception {
        authUseCase.register("budi", "Budi", "rahasia123");
        assertThrows(ValidationException.class,
                () -> authUseCase.register("budi", "Budi Lain", "lain1234"));
    }

    @Test
    void registerRejectsBlankOrShortFields() {
        assertThrows(ValidationException.class, () -> authUseCase.register(null, "Budi", "rahasia123"));
        assertThrows(ValidationException.class, () -> authUseCase.register("budi", " ", "rahasia123"));
        assertThrows(ValidationException.class, () -> authUseCase.register("budi", "Budi", ""));
        assertThrows(ValidationException.class, () -> authUseCase.register("budi", "Budi", "pendek"));
    }

    @Test
    void loginRejectsBlankUnknownOrWrongPassword() throws Exception {
        authUseCase.register("budi", "Budi", "rahasia123");
        assertThrows(ValidationException.class, () -> authUseCase.login("", "rahasia123"));
        assertThrows(ValidationException.class, () -> authUseCase.login("budi", " "));
        assertThrows(ValidationException.class, () -> authUseCase.login("tidak_ada", "rahasia123"));
        assertThrows(ValidationException.class, () -> authUseCase.login("budi", "salah123"));
    }

    @Test
    void ensureRootAdminCreatesOnceAndSyncsPassword() throws Exception {
        authUseCase.ensureRootAdmin("admin", "admin123");
        authUseCase.ensureRootAdmin("admin", "admin123");
        assertEquals(1, userRepository.findAll().size());
        assertEquals(Role.ADMIN, userRepository.findByUsername("admin").orElseThrow().role());

        authUseCase.ensureRootAdmin("admin", "Jose12345");
        assertEquals("admin", authUseCase.login("admin", "Jose12345").username());

        userRepository.save(new User(0, "legacy", "old-sha256-hash", "Legacy Admin", Role.ADMIN, null));
        authUseCase.ensureRootAdmin("legacy", "Jose12345");
        assertEquals("legacy", authUseCase.login("legacy", "Jose12345").username());
    }

    @Test
    void ensureRootAdminSkipsBlank() throws Exception {
        authUseCase.ensureRootAdmin("", "admin");
        authUseCase.ensureRootAdmin("admin", "");
        assertEquals(0, userRepository.findAll().size());
    }
}
