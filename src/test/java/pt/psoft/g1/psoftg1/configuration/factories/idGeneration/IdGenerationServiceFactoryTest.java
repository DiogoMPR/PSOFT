package pt.psoft.g1.psoftg1.configuration.factories.idGeneration;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationServiceFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationService;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IdGenerationService;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IdGenerationServiceFactory}.
 *
 * <p>This test class includes both:
 * <ul>
 *     <li><b>Opaque-box tests</b> — verifying external behavior and returned instance.</li>
 *     <li><b>Transparent-box tests</b> — checking class type, creation consistency, and instance behavior.</li>
 * </ul>
 * </p>
 */
class IdGenerationServiceFactoryTest {

    private IdGenerationServiceFactory sut;


    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that the factory creates a non-null instance of {@link IIdGenerationService}.
         */
        @Test
        void createService_ShouldReturnNonNullService() {
            // Arrange
            sut = new IdGenerationServiceFactory();

            // Act
            IIdGenerationService service = sut.createService();

            // Assert
            assertNotNull(service, "Factory must return a non-null IIdGenerationService instance");
        }

        /**
         * Verifies that the factory returns an object implementing {@link IIdGenerationService}.
         */
        @Test
        void createService_ShouldReturnIIdGenerationServiceImplementation() {
            // Arrange
            sut = new IdGenerationServiceFactory();

            // Act
            IIdGenerationService service = sut.createService();

            // Assert
            assertTrue(service instanceof IIdGenerationService,
                    "Returned instance must implement IIdGenerationService");
        }

        /**
         * Verifies that two calls to {@link IdGenerationServiceFactory#createService()} return
         * different instances (factory pattern: no singleton enforced).
         */
        @Test
        void createService_ShouldReturnNewInstanceEachTime() {
            // Arrange
            sut = new IdGenerationServiceFactory();

            // Act
            IIdGenerationService first = sut.createService();
            IIdGenerationService second = sut.createService();

            // Assert
            assertNotSame(first, second, "Factory must return a new instance for each call");
        }

    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that the concrete type returned by {@link IdGenerationServiceFactory}
         * is exactly {@link IdGenerationService}.
         */
        @Test
        void createService_ShouldReturnConcreteIdGenerationService() {
            // Arrange
            sut = new IdGenerationServiceFactory();

            // Act
            IIdGenerationService service = sut.createService();

            // Assert
            assertEquals(IdGenerationService.class, service.getClass(),
                    "Factory should instantiate the concrete IdGenerationService class");
        }

        /**
         * Ensures that the created {@link IdGenerationService} is functional,
         * i.e., it can generate valid IDs.
         */
        @Test
        void createdService_ShouldGenerateValidId() {
            // Arrange
            sut = new IdGenerationServiceFactory();
            IIdGenerationService service = sut.createService();

            // Act
            String id = service.generateId(pt.psoft.g1.psoftg1.shared.services.idGeneration.IdFormat.BASE65);

            // Assert
            assertNotNull(id, "Generated ID should not be null");
            assertEquals(6, id.length(), "Generated ID should have 6 characters (BASE65 format)");
        }
    }
}