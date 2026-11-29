package com.intek.sigi.services.zuri;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Carga casos y alertas de demostración para probar a Zuri.
 *
 * Solo se activa si SIGI se arranca con la propiedad zuri.datos-demo=true, por ejemplo:
 *   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--zuri.datos-demo=true"
 *
 * Así no se mezclan datos de prueba en la base de datos de quien no los pidió.
 * Si los datos DEMO ya existen, no hace nada.
 */
@Component
@ConditionalOnProperty(name = "zuri.datos-demo", havingValue = "true")
public class DatosDemoZuri implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosDemoZuri.class);

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    public DatosDemoZuri(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        Integer existentes = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM caso WHERE consecutivo LIKE 'DEMO-%'", Integer.class);

        if (existentes != null && existentes > 0) {
            log.info("Zuri: los datos de demostración ya existen ({} casos DEMO). No se cargan de nuevo.", existentes);
            return;
        }

        ResourceDatabasePopulator script = new ResourceDatabasePopulator(
                new ClassPathResource("demo/zuri-datos-demo.sql"));
        script.setSqlScriptEncoding("UTF-8");
        script.execute(dataSource);

        log.info("Zuri: datos de demostración cargados (6 casos DEMO y 7 alertas).");
    }
}
