package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.repository.InMemoryUserRepository;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.usecase.AuthUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        User registered = authUseCase.register("budi", "Budi Santoso", "rahasia");
        assertEquals(Role.USER, registered.role());

        User loggedIn = authUseCase.login("budi", "rahasia");
        assertEquals(registered.id(), loggedIn.id());
    }

    @Test
    void registerRejectsDuplicateUsername() throws Exception {
        authUseCase.register("budi", "Budi", "rahasia");
        assertThrows(ValidationException.class,
                () -> authUseCase.register("budi", "Budi Lain", "lain"));
    }

    @Test
    void registerRejectsBlankFields() {
        assertThrows(ValidationException.class, () -> authUseCase.register(null, "Budi", "rahasia"));
        assertThrows(ValidationException.class, () -> authUseCase.register("budi", " ", "rahasia"));
        assertThrows(ValidationException.class, () -> authUseCase.register("budi", "Budi", ""));
    }

    @Test
    void loginRejectsBlankUnknownOrWrongPassword() throws Exception {
        authUseCase.register("budi", "Budi", "rahasia");
        assertThrows(ValidationException.class, () -> authUseCase.login("", "rahasia"));
        assertThrows(ValidationException.class, () -> authUseCase.login("budi", " "));
        assertThrows(ValidationException.class, () -> authUseCase.login("tidak_ada", "rahasia"));
        assertThrows(ValidationException.class, () -> authUseCase.login("budi", "salah"));
    }

    @Test
    void ensureRootAdminCreatesOnce() throws Exception {
        authUseCase.ensureRootAdmin("admin", "admin");
        authUseCase.ensureRootAdmin("admin", "admin");
        assertEquals(1, userRepository.findAll().size());
        assertEquals(Role.ADMIN, userRepository.findByUsername("admin").orElseThrow().role());
    }

    @Test
    void ensureRootAdminSkipsBlank() throws Exception {
        authUseCase.ensureRootAdmin("", "admin");
        authUseCase.ensureRootAdmin("admin", "");
        assertEquals(0, userRepository.findAll().size());
    }
}
