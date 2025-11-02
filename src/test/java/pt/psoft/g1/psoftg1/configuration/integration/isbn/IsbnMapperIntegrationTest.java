package pt.psoft.g1.psoftg1.configuration.integration.isbn;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnDTO;
import pt.psoft.g1.psoftg1.bookmanagement.api.IsbnMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Isbn;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests between {@link IsbnMapper}, {@link IsbnDTO} and {@link Isbn}.
 *
 * <p>This test suite verifies that mapping between DTOs and domain objects
 * behaves correctly and enforces ISBN validation rules.</p>
 *
 * <p><b>Test Type:</b> Functional Transparent-Box Integration Tests</p>
 * <p><b>SUT:</b> {@link IsbnMapper}</p>
 */
public class IsbnMapperIntegrationTest {

    // SUT: IsbnMapper + IsbnDTO + Isbn(domain class)
    private IsbnDTO validDto13;
    private IsbnDTO validDto10;

    @BeforeEach
    void setup() {
        validDto13 = new IsbnDTO();
        validDto13.setIsbn("9780306406157");

        validDto10 = new IsbnDTO();
        validDto10.setIsbn("0306406152");
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxIntegrationTests {

        /**
         * Ensures a valid ISBN-13 DTO is successfully converted to a domain object.
         */
        @Test
        void fromDtoToDomain_ShouldCreateValidIsbn_WhenIsbn13Provided() {
            // Act
            Isbn domain = IsbnMapper.fromDtoToDomain(validDto13);

            // Assert
            assertNotNull(domain, "Domain object should not be null");
            assertEquals("9780306406157", domain.toString(), "Domain ISBN should match the DTO value");
        }

        /**
         * Ensures a valid ISBN-10 DTO is successfully converted to a domain object.
         */
        @Test
        void fromDtoToDomain_ShouldCreateValidIsbn_WhenIsbn10Provided() {
            // Act
            Isbn domain = IsbnMapper.fromDtoToDomain(validDto10);

            // Assert
            assertNotNull(domain);
            assertEquals("0306406152", domain.toString());
        }

        /**
         * Ensures an invalid ISBN-13 value causes an exception.
         */
        @Test
        void fromDtoToDomain_ShouldThrow_WhenInvalidIsbnProvided() {
            // Arrange
            IsbnDTO invalidDto = new IsbnDTO();
            invalidDto.setIsbn("9780306406158");

            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> IsbnMapper.fromDtoToDomain(invalidDto),
                    "Expected exception for invalid ISBN");
            assertTrue(ex.getMessage().contains("Invalid ISBN-13"), "Error message should mention invalid ISBN");
        }

        /**
         * Ensures conversion to DTO works correctly.
         */
        @Test
        void toDto_ShouldReturnEquivalentDto_WhenGivenValidIsbnString() {
            // Act
            IsbnDTO dto = IsbnMapper.toDto("9780306406157");

            // Assert
            assertNotNull(dto);
            assertEquals("9780306406157", dto.getIsbn());
        }

        /**
         * Ensures conversion from DTO to string works correctly.
         */
        @Test
        void fromDto_ShouldReturnSameString_WhenDtoHasValidValue() {
            // Act
            String isbn = IsbnMapper.fromDto(validDto13);

            // Assert
            assertEquals("9780306406157", isbn);
        }

        /**
         * Ensures null DTO returns null string when using {@link IsbnMapper#fromDto(IsbnDTO)}.
         */
        @Test
        void fromDto_ShouldReturnNull_WhenDtoIsNull() {
            // Act
            String isbn = IsbnMapper.fromDto(null);

            // Assert
            assertNull(isbn);
        }

        /**
         * Ensures null values in DTO trigger validation exception.
         */
        @Test
        void fromDtoToDomain_ShouldThrow_WhenIsbnValueIsNull() {
            // Arrange
            IsbnDTO dto = new IsbnDTO();

            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> IsbnMapper.fromDtoToDomain(dto));
            assertTrue(ex.getMessage().contains("cannot be null"));
        }

        /**
         * Ensures round-trip mapping (DTO → Domain → DTO) preserves the ISBN value.
         */
        @Test
        void dtoToDomainToDto_ShouldPreserveIsbnValue() {
            // Act
            Isbn domain = IsbnMapper.fromDtoToDomain(validDto13);
            IsbnDTO result = IsbnMapper.toDto(domain.toString());

            // Assert
            assertEquals(validDto13.getIsbn(), result.getIsbn(),
                    "Round-trip mapping should preserve ISBN value");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxIntegrationTests {

        /**
         * Verifies that the internal ISBN field in the {@link Isbn} domain object
         * correctly stores the validated value.
         */
        @Test
        void internalField_ShouldMatchValue_WhenIsbnIsCreatedFromValidDto() throws Exception {
            // Arrange
            Isbn domain = IsbnMapper.fromDtoToDomain(validDto13);
            Field field = Isbn.class.getDeclaredField("isbn");
            field.setAccessible(true);
            String internalValue = (String) field.get(domain);

            // Assert
            assertEquals("9780306406157", internalValue,
                    "Internal field 'isbn' should match provided value");
        }

        /**
         * Ensures that the constructor of {@link Isbn} enforces validation logic internally.
         */
        @Test
        void constructor_ShouldThrow_WhenIsbnIsInvalid() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Isbn("9780306406158"),
                    "Constructor should reject invalid ISBN values");
        }

        /**
         * Ensures that internal validation correctly differentiates ISBN-10 and ISBN-13 formats.
         */
        @Test
        void validationLogic_ShouldAcceptBothFormats() {
            // Act
            Isbn isbn10 = new Isbn("0306406152");
            Isbn isbn13 = new Isbn("9780306406157");

            // Assert
            assertNotNull(isbn10);
            assertNotNull(isbn13);
            assertEquals(10, isbn10.toString().length(), "ISBN-10 should have 10 characters");
            assertEquals(13, isbn13.toString().length(), "ISBN-13 should have 13 characters");
        }
    }
}
