package com.censoms;

import com.censoms.domain.Persona;
import com.censoms.repository.PersonaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class CensoMsApplicationTests {

    @Autowired
    private PersonaRepository repository;

    @Test
    void elContextoSeIniciaCorrectamente() {
        assertThat(repository).isNotNull();
    }

    @Test
    void persisteYBuscaPorDni() {
        Persona persona = new Persona("López, Ana", "12345678");
        persona.setCuil("20123456789");
        persona.setFechaNacimiento(LocalDate.of(1990, 1, 15));
        repository.save(persona);

        assertThat(repository.findByDni("12345678")).isPresent();
        assertThat(repository.existsByDni("12345678")).isTrue();
    }
}
