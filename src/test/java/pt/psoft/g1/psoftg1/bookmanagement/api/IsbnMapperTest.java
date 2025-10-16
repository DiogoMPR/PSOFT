package pt.psoft.g1.psoftg1.bookmanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import pt.psoft.g1.psoftg1.bookmanagement.model.Isbn;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link IsbnMapper}.
 * <p>
 * This test class verifies that the mapper correctly handles conversions
 * between {@link IsbnDTO} and {@link Isbn}, validating both normal and exceptional cases.
 * </p>
 */
class IsbnMapperTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that a valid ISBN string is correctly converted into an {@link IsbnDTO}
         * with the same ISBN value.
         */
        @Test
        void shouldConvertStringToDto() {
            // Arrange
            String isbnValue = "9783161484100";

            // Act
            IsbnDTO dto = IsbnMapper.toDto(isbnValue);

            // Assert
            assertNotNull(dto);
            assertEquals(isbnValue, dto.getIsbn());
        }

        /**
         * Verifies that an {@link IsbnDTO} can be correctly converted back to its ISBN string.
         */
        @Test
        void shouldExtractStringFromDto() {
            // Arrange
            IsbnDTO dto = new IsbnDTO();
            dto.setIsbn("9783161484100");

            // Act
            String result = IsbnMapper.fromDto(dto);

            // Assert
            assertEquals("9783161484100", result);
        }

        /**
         * Confirms that calling {@link IsbnMapper#fromDto(IsbnDTO)} with {@code null}
         * safely returns {@code null} without throwing exceptions.
         */
        @Test
        void shouldReturnNullWhenDtoIsNull() {
            // Assert
            assertNull(IsbnMapper.fromDto(null));
        }

        /**
         * Ensures that converting a {@code null} DTO to a domain object
         * throws an {@link IllegalArgumentException}.
         */
        @Test
        void shouldThrowWhenDtoIsNull() {
            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> IsbnMapper.fromDtoToDomain(null));

            assertEquals("IsbnDTO or its ISBN value cannot be null.", ex.getMessage());
        }

        /**
         * Ensures that attempting to convert a DTO with a {@code null} ISBN field
         * to a domain object throws an {@link IllegalArgumentException}.
         */
        @Test
        void shouldThrowWhenDtoHasNullIsbn() {
            // Arrange
            IsbnDTO dto = new IsbnDTO();

            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> IsbnMapper.fromDtoToDomain(dto));

            assertEquals("IsbnDTO or its ISBN value cannot be null.", ex.getMessage());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Ensures that converting from String → DTO → Domain → DTO again preserves
         * the original ISBN value (round-trip consistency).
         * <p>
         * The {@link Isbn} constructor is mocked to isolate the mapper logic
         * from the internal validation of {@link Isbn}.
         * </p>
         */
        @Test
        void roundTripConversionPreservesIsbn() {
            // Arrange
            String originalIsbn = "9783161484100";

            try (MockedConstruction<Isbn> mocked = Mockito.mockConstruction(Isbn.class,
                    (mock, context) -> when(mock.toString()).thenReturn(originalIsbn))) {

                // Act
                IsbnDTO dto = IsbnMapper.toDto(originalIsbn);
                Isbn domain = IsbnMapper.fromDtoToDomain(dto);
                IsbnDTO finalDto = IsbnMapper.toDto(domain.toString());

                // Assert
                assertEquals(originalIsbn, finalDto.getIsbn());
                verifyNoInteractions(domain);
            }
        }


        /**
         * Verifies that converting a DTO to a domain {@link Isbn} object
         * results in a new instance, ensuring the DTO is not reused.
         */
        @Test
        void shouldCreateNewObjectNotReuseDto() {
            // Arrange
            IsbnDTO dto = new IsbnDTO();
            dto.setIsbn("9783161484100");

            try (MockedConstruction<Isbn> ignored = Mockito.mockConstruction(Isbn.class)) {
                // Act
                Isbn domain = IsbnMapper.fromDtoToDomain(dto);

                // Assert
                assertNotSame(dto, domain);
            }
        }


        /**
         * Ensures that the {@link IsbnMapper#toDto(String)} method correctly handles
         * an empty string input by returning a non-null DTO with an empty ISBN value.
         */
        @Test
        void shouldCreateDtoForEmptyString() {
            // Arrange & Act
            IsbnDTO dto = IsbnMapper.toDto("");

            // Assert
            assertNotNull(dto);
            assertEquals("", dto.getIsbn());
        }

        /**
         * Verifies that multiple calls to {@link IsbnMapper#toDto(String)} with the same
         * ISBN string produce distinct {@link IsbnDTO} instances with equivalent ISBN values.
         */
        @Test
        void shouldProduceEquivalentDtos() {
            // Arrange & Act
            IsbnDTO dto1 = IsbnMapper.toDto("9783161484100");
            IsbnDTO dto2 = IsbnMapper.toDto("9783161484100");

            // Assert
            assertNotSame(dto1, dto2);
            assertEquals(dto1.getIsbn(), dto2.getIsbn());
        }
    }
}