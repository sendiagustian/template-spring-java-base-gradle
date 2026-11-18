package com.sendistudio.base.app.helpers;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

import javax.sql.DataSource;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import com.sendistudio.base.app.properties.DatabaseEngine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Runs the seed scripts in {@code db/seeder/<engine>/} (sorted by name: S1__, S2__, ...) against the configured
 * database. Every script must be idempotent (insert only when the row does not exist yet), because seeding has no
 * history table and can run any number of times. Schema changes never go here; they belong in db/migration.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeederHelper {

    private final DataSource dataSource;
    private final DatabaseEngine engine;

    public void seed() {
        Resource[] scripts = findScripts();
        if (scripts.length == 0) {
            log.info("No seed scripts for {}", engine.name().toLowerCase());
            return;
        }
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(scripts);
        populator.setSqlScriptEncoding("UTF-8");
        populator.execute(dataSource);
        log.info("Ran {} seed script(s) for {}", scripts.length, engine.name().toLowerCase());
    }

    private Resource[] findScripts() {
        String pattern = "classpath:db/seeder/" + engine.name().toLowerCase() + "/S*__*.sql";
        try {
            Resource[] scripts = new PathMatchingResourcePatternResolver().getResources(pattern);
            Arrays.sort(scripts, Comparator.comparingInt(SeederHelper::version));
            return scripts;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read seed scripts at " + pattern, e);
        }
    }

    // S12__name.sql -> 12, so S10 runs after S9
    private static int version(Resource script) {
        String name = String.valueOf(script.getFilename());
        return Integer.parseInt(name.substring(1, name.indexOf("__")));
    }
}
