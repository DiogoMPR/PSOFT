package pt.psoft.g1.psoftg1.idGeneration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import pt.psoft.g1.psoftg1.PsoftG1Application;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Base integration test ensuring that the full Spring Boot application context
 * loads successfully before running specific integration suites.
 *
 * This acts as the root verification test for all integration modules.
 */

@SpringBootTest(classes = PsoftG1Application.class)
class IntegrationApplicationContextTest {
    @Test
    void contextLoadsForIntegrationLayer() {
        assertTrue(true);
    }
}