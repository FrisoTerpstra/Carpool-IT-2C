package com.nhlstenden.carpool;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;

// All tests share this context and use Testcontainers, never the developer's database.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"dev", "test"})
abstract class DatabaseIntegrationTest
{
}