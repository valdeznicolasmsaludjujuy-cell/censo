package com.censoms;

import com.censoms.domain.Persona;
import com.censoms.domain.Legajo;
import com.censoms.domain.UdoPresupuestaria;
import com.censoms.repository.LegajoRepository;
import com.censoms.repository.PersonaRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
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

    @Autowired
    private LegajoRepository legajoRepository;

    @Autowired
    private UdoPresupuestariaRepository udoRepository;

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

    @Test
    void filtraPersonasYLegajosPorLaUdoDelLegajoMasReciente() {
        UdoPresupuestaria primeraUdo = guardarUdo("SCOPE-A");
        UdoPresupuestaria segundaUdo = guardarUdo("SCOPE-B");
        String dniBase = String.format("%08d", System.nanoTime() % 100_000_000);
        Persona personaConCambioDeUdo = repository.save(new Persona("Persona A", dniBase));
        Persona personaEnPrimeraUdo = repository.save(new Persona(
                "Persona B", String.format("%08d", (Long.parseLong(dniBase) + 1) % 100_000_000)));
        guardarLegajo(personaConCambioDeUdo, primeraUdo);
        guardarLegajo(personaConCambioDeUdo, segundaUdo);
        Legajo legajoVigenteEnPrimeraUdo = guardarLegajo(personaEnPrimeraUdo, primeraUdo);

        assertThat(repository.findAllByLatestLegajoUdoId(primeraUdo.getIdUdo()))
                .extracting(Persona::getIdPersona)
                .containsExactly(personaEnPrimeraUdo.getIdPersona());
        assertThat(legajoRepository.findLatestByUdoId(primeraUdo.getIdUdo()))
                .extracting(Legajo::getIdLegajo)
                .containsExactly(legajoVigenteEnPrimeraUdo.getIdLegajo());
    }

    private UdoPresupuestaria guardarUdo(String codigo) {
        UdoPresupuestaria udo = new UdoPresupuestaria();
        udo.setCodigo(codigo + "-" + System.nanoTime());
        udo.setDescripcion(codigo);
        return udoRepository.save(udo);
    }

    private Legajo guardarLegajo(Persona persona, UdoPresupuestaria udo) {
        Legajo legajo = new Legajo();
        legajo.setPersona(persona);
        legajo.setUdo(udo);
        return legajoRepository.save(legajo);
    }
}
