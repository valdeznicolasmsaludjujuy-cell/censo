package com.censoms;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class SchemaCreationCheck {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void creaElEsquemaEnMysql() {
        List<String> tablas = jdbc.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = DATABASE() ORDER BY table_name",
                String.class);
        System.out.println("TABLAS CREADAS (" + tablas.size() + "): " + tablas);
        assertThat(tablas)
                .contains("personas", "legajo", "novedades", "unidades_organizativas", "historial_laboral")
                .doesNotContain("user_roles", "user_udos");
    }
}
