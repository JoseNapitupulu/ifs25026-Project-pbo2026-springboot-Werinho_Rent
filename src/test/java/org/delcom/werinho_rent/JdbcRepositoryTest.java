package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.repository.JdbcTangkapanRepository;
import org.delcom.werinho_rent.adapter.repository.JdbcUserRepository;
import org.delcom.werinho_rent.adapter.repository.SchemaInitializer;
import org.delcom.werinho_rent.domain.entity.MetodeTangkap;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JdbcRepositoryTest {

    private JdbcUserRepository userRepository;
    private JdbcTangkapanRepository tangkapanRepository;

    @BeforeEach
    void setUp() {
        DataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:dengke_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(dataSource);
        userRepository = new JdbcUserRepository(dataSource);
        tangkapanRepository = new JdbcTangkapanRepository(dataSource);
    }

    @Test
    void schemaInitializerThrowsOnSqlError() throws Exception {
        DataSource broken = mock(DataSource.class);
        when(broken.getConnection()).thenThrow(new SQLException("boom"));
        assertThrows(IllegalStateException.class, () -> SchemaInitializer.initialize(broken));
    }

    @Test
    void userCrudAndUsernameLookup() {
        User saved = userRepository.save(new User(0, "budi", "hash", "Budi", Role.USER, null));
        assertTrue(saved.id() > 0);
        assertTrue(userRepository.existsByUsername("budi"));
        assertFalse(userRepository.existsByUsername("tidak_ada"));
        assertEquals(1, userRepository.findAll().size());
        assertEquals("Budi", userRepository.findById(saved.id()).orElseThrow().fullName());

        userRepository.save(saved.withFullName("Budi Updated"));
        assertEquals("Budi Updated", userRepository.findByUsername("budi").orElseThrow().fullName());

        userRepository.deleteById(saved.id());
        assertFalse(userRepository.findById(saved.id()).isPresent());
    }

    @Test
    void tangkapanCrudAndNewestFirstOrdering() {
        User user = userRepository.save(new User(0, "poltak", "hash", "Poltak", Role.USER, null));
        LocalDateTime t1 = LocalDateTime.of(2026, 5, 1, 7, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 5, 1, 16, 30);

        Tangkapan first = tangkapanRepository.save(new Tangkapan(
                0, user.id(), "Mujair", 300L, MetodeTangkap.PANCING, "Dermaga Balige", null, t1));
        Tangkapan second = tangkapanRepository.save(new Tangkapan(
                0, user.id(), "Pora-pora", 500L, MetodeTangkap.BUBU, "Lumban Silintong", "foto.jpg", t2));

        assertTrue(first.id() > 0);
        assertEquals("Mujair", tangkapanRepository.findById(first.id()).orElseThrow().jenisIkan());

        List<Tangkapan> byUser = tangkapanRepository.findByUserId(user.id());
        assertEquals(2, byUser.size());
        assertEquals(second.id(), byUser.get(0).id());
        assertEquals(2, tangkapanRepository.findAll().size());

        Tangkapan updated = tangkapanRepository.save(
                first.withDetails("Ikan Mas", 1250L, MetodeTangkap.JARING, "Balige", "mas.jpg"));
        assertEquals("Ikan Mas", tangkapanRepository.findById(updated.id()).orElseThrow().jenisIkan());
        assertEquals(1250L, tangkapanRepository.findById(updated.id()).orElseThrow().beratGram());

        tangkapanRepository.deleteById(first.id());
        assertFalse(tangkapanRepository.findById(first.id()).isPresent());
    }
}
