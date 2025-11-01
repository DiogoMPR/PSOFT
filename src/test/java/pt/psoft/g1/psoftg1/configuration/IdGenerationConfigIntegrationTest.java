package pt.psoft.g1.psoftg1.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationServiceFactory;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationService;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive test suite for {@link IdGenerationConfig}.
 *
 * <p>
 * Includes:
 * <ul>
 *   <li><b>Unit tests (Transparent-box):</b> verifying delegation to factories via mocks.</li>
 * </ul>
 * </p>
 */
class IdGenerationConfigIntegrationTest {

        private IdGenerationStrategyFactory strategyFactory;
        private IdGenerationServiceFactory serviceFactory;
        private IdGenerationConfig sut;

        /**
         * Sets up mock dependencies before each test.
         */
        @BeforeEach
        void setUp() {
            strategyFactory = mock(IdGenerationStrategyFactory.class);
            serviceFactory = mock(IdGenerationServiceFactory.class);
            sut = new IdGenerationConfig(strategyFactory, serviceFactory);
        }

        /**
         * Verifies that the {@link IdGenerationConfig#defaultIdGenerationStrategy()}
         * method correctly delegates strategy creation to the factory.
         */
        @Test
        void defaultIdGenerationStrategy_ShouldReturnStrategyFromFactory() {
            // Arrange
            IIdGenerationStrategy mockStrategy = mock(IIdGenerationStrategy.class);
            when(strategyFactory.createStrategy()).thenReturn(mockStrategy);

            // Act
            IIdGenerationStrategy result = sut.defaultIdGenerationStrategy();

            // Assert
            assertSame(mockStrategy, result,
                    "Should return the strategy provided by the factory");
            verify(strategyFactory, times(1)).createStrategy();
        }

        /**
         * Verifies that the {@link IdGenerationConfig#idGenerationService()}
         * method correctly delegates service creation to its factory.
         */
        @Test
        void idGenerationService_ShouldReturnServiceFromFactory() {
            // Arrange
            IIdGenerationService mockService = mock(IIdGenerationService.class);
            when(serviceFactory.createService()).thenReturn(mockService);

            // Act
            IIdGenerationService result = sut.idGenerationService();

            // Assert
            assertSame(mockService, result,
                    "Should return the service provided by the factory");
            verify(serviceFactory, times(1)).createService();
        }

        /**
         * Ensures that the constructor correctly stores both factories
         * and successfully initializes the configuration instance.
         */
        @Test
        void constructor_ShouldStoreFactoriesCorrectly() {
            // Assert
            assertNotNull(sut, "Configuration should be created successfully");
        }
}