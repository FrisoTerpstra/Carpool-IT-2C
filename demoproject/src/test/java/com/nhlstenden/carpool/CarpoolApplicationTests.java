package com.nhlstenden.carpool;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CarpoolApplicationTests extends DatabaseIntegrationTest
{
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void testSchema_runInitializationAgain_resetsDataAndRestoresSeedLocations()
    {
        // Run the same scripts twice in an isolated database to verify repeatability.
        ResourceDatabasePopulator scripts = new ResourceDatabasePopulator(
                new ClassPathResource("schema.sql"), new ClassPathResource("data.sql"));
        scripts.execute(this.jdbcTemplate.getDataSource());
        this.jdbcTemplate.update("INSERT INTO locations (name, address) VALUES (?, ?)",
                "Temporary test campus", "Not a real address");

        scripts.execute(this.jdbcTemplate.getDataSource());

        Integer locationCount = this.jdbcTemplate.queryForObject("SELECT COUNT(*) FROM locations", Integer.class);
        assertEquals(Integer.valueOf(3), locationCount);
        assertEquals("carpool_test", this.jdbcTemplate.queryForObject("SELECT DATABASE()", String.class));
    }
}
