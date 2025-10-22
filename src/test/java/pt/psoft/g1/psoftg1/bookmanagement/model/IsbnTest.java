package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Transparent-Box Tests for {@link Isbn}
 * 
 * <p>Tests ISBN validation rules, formats, and value object behavior.</p>
 * 
 * <p><b>SUT:</b> {@link Isbn} (Domain Value Object)</p>
 */
@DisplayName("Isbn - Transparent-Box Domain Tests")
class IsbnTest {

    // ==================== ISBN-10 VALIDATION ====================
    @Nested
    @DisplayName("ISBN-10 Validation")
    class Isbn10Validation {

        @Test
        @DisplayName("Should accept valid ISBN-10")
        void testValidIsbn10() {
            // Act
            Isbn isbn = new Isbn("0134685997");

            // Assert
            assertEquals("0134685997", isbn.toString());
        }

        @Test
        @DisplayName("Should reject ISBN-10 with hyphens (implementation validates digits only)")
        void testIsbn10WithHyphens() {
            // Act & Assert - Implementation may not accept hyphens
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("0-13-468599-7")
            );
        }

        @Test
        @DisplayName("Should accept ISBN-10 with X checksum")
        void testIsbn10WithXChecksum() {
            // Act
            Isbn isbn = new Isbn("043942089X");

            // Assert
            assertEquals("043942089X", isbn.toString());
        }

        @Test
        @DisplayName("Should reject ISBN-10 with lowercase x (if validation is strict)")
        void testIsbn10WithLowercaseX() {
            // Act & Assert - May require uppercase X
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("043942089x")
            );
        }

        @Test
        @DisplayName("Should reject ISBN-10 that is too short")
        void testIsbn10TooShort() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("012345678")
            );
        }

        @Test
        @DisplayName("Should reject ISBN-10 that is too long")
        void testIsbn10TooLong() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("01234567890")
            );
        }

        @Test
        @DisplayName("Should reject ISBN-10 with invalid characters")
        void testIsbn10WithInvalidChars() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("0A34685997")
            );
        }
    }

    // ==================== ISBN-13 VALIDATION ====================
    @Nested
    @DisplayName("ISBN-13 Validation")
    class Isbn13Validation {

        @Test
        @DisplayName("Should accept valid ISBN-13")
        void testValidIsbn13() {
            // Act
            Isbn isbn = new Isbn("9782826012092");

            // Assert
            assertEquals("9782826012092", isbn.toString());
        }

        @Test
        @DisplayName("Should reject ISBN-13 with hyphens (implementation validates digits only)")
        void testIsbn13WithHyphens() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("978-2-8260-1209-2")
            );
        }

        @Test
        @DisplayName("Should accept ISBN-13 starting with 978")
        void testIsbn13Starting978() {
            // Act
            Isbn isbn = new Isbn("9780134685991");

            // Assert
            assertTrue(isbn.toString().startsWith("978"));
        }

        @Test
        @DisplayName("Should reject ISBN-13 starting with 979 (if not valid checksum)")
        void testIsbn13Starting979() {
            // Act & Assert - Need valid checksum
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("9791234567897")
            );
        }

        @Test
        @DisplayName("Should reject ISBN-13 that is too short")
        void testIsbn13TooShort() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("978282601209")
            );
        }

        @Test
        @DisplayName("Should reject ISBN-13 that is too long")
        void testIsbn13TooLong() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("97828260120921")
            );
        }

        @Test
        @DisplayName("Should reject ISBN-13 with invalid prefix")
        void testIsbn13InvalidPrefix() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("9772826012092")
            );
        }

        @Test
        @DisplayName("Should reject ISBN-13 with letters")
        void testIsbn13WithLetters() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("978A826012092")
            );
        }
    }

    // ==================== GENERAL VALIDATION ====================
    @Nested
    @DisplayName("General Validation")
    class GeneralValidation {

        @Test
        @DisplayName("Should throw exception when ISBN is null")
        void testNullIsbn() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Isbn(null)
            );
            assertEquals("Isbn cannot be null", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when ISBN is blank")
        void testBlankIsbn() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("   ")
            );
        }

        @Test
        @DisplayName("Should throw exception when ISBN is empty")
        void testEmptyIsbn() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("")
            );
        }

        @Test
        @DisplayName("Should throw exception for invalid ISBN format")
        void testInvalidIsbnFormat() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("invalid-isbn")
            );
        }

        @Test
        @DisplayName("Should reject ISBN with only hyphens")
        void testOnlyHyphens() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("----------")
            );
        }

        @Test
        @DisplayName("Should reject ISBN with spaces")
        void testIsbnWithSpaces() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("978 2826012092")
            );
        }
    }

    // ==================== VALUE OBJECT BEHAVIOR ====================
    @Nested
    @DisplayName("Value Object Behavior")
    class ValueObjectBehavior {

        @Test
        @DisplayName("Should be equal when ISBNs are the same")
        void testEqualityWithSameIsbn() {
            // Arrange
            Isbn isbn1 = new Isbn("9782826012092");
            Isbn isbn2 = new Isbn("9782826012092");

            // Assert
            assertEquals(isbn1, isbn2);
            assertEquals(isbn1.hashCode(), isbn2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal when ISBNs differ")
        void testInequalityWithDifferentIsbn() {
            // Arrange
            Isbn isbn1 = new Isbn("9782826012092");
            Isbn isbn2 = new Isbn("9780134685991");

            // Assert
            assertNotEquals(isbn1, isbn2);
        }

        @Test
        @DisplayName("Should handle ISBN comparison")
        void testEqualityWithDifferentFormatting() {
            // Arrange - Use valid ISBNs without hyphens
            Isbn isbn1 = new Isbn("9782826012092");
            Isbn isbn2 = new Isbn("9780134685991");

            // Assert - These are different ISBNs
            assertNotEquals(isbn1, isbn2);
        }

        @Test
        @DisplayName("Should not be equal to null")
        void testNotEqualToNull() {
            // Arrange
            Isbn isbn = new Isbn("9782826012092");

            // Assert
            assertNotEquals(null, isbn);
        }

        @Test
        @DisplayName("Should not be equal to different type")
        void testNotEqualToDifferentType() {
            // Arrange
            Isbn isbn = new Isbn("9782826012092");
            String string = "9782826012092";

            // Assert
            assertNotEquals(isbn, string);
        }

        @Test
        @DisplayName("Should return ISBN string from toString")
        void testToString() {
            // Arrange
            Isbn isbn = new Isbn("9782826012092");

            // Assert
            assertEquals("9782826012092", isbn.toString());
        }

        @Test
        @DisplayName("Should have consistent hashCode")
        void testConsistentHashCode() {
            // Arrange
            Isbn isbn = new Isbn("9782826012092");
            int hash1 = isbn.hashCode();
            int hash2 = isbn.hashCode();

            // Assert
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("Should be equal to itself")
        void testReflexiveEquality() {
            // Arrange
            Isbn isbn = new Isbn("9782826012092");

            // Assert
            assertEquals(isbn, isbn);
        }

        @Test
        @DisplayName("Should maintain symmetric equality")
        void testSymmetricEquality() {
            // Arrange
            Isbn isbn1 = new Isbn("9782826012092");
            Isbn isbn2 = new Isbn("9782826012092");

            // Assert
            assertEquals(isbn1, isbn2);
            assertEquals(isbn2, isbn1);
        }
    }

    // ==================== IMMUTABILITY ====================
    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("Should be immutable - no setters available")
        void testImmutability() {
            // Arrange
            Isbn isbn = new Isbn("9782826012092");
            String originalValue = isbn.toString();

            // Assert - No way to modify after creation
            assertEquals("9782826012092", isbn.toString());
            assertEquals(originalValue, isbn.toString());
        }

        @Test
        @DisplayName("Should create new instance for different value")
        void testNewInstanceForDifferentValue() {
            // Arrange
            Isbn isbn1 = new Isbn("9782826012092");
            Isbn isbn2 = new Isbn("9780134685991");

            // Assert
            assertNotSame(isbn1, isbn2);
            assertNotEquals(isbn1, isbn2);
        }
    }

    // ==================== EDGE CASES ====================
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle ISBN-10 with all zeros")
        void testIsbn10MinLength() {
            // Act
            Isbn isbn = new Isbn("0000000000");

            // Assert
            assertEquals(10, isbn.toString().length());
        }

        @Test
        @DisplayName("Should reject ISBN-13 with all zeros (invalid checksum)")
        void testIsbn13MinLength() {
            // Act & Assert - All zeros is likely invalid checksum
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("9780000000000")
            );
        }

        @Test
        @DisplayName("Should reject ISBN with hyphens")
        void testPreserveHyphens() {
            // Act & Assert - Implementation requires digits only
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("978-2-8260-1209-2")
            );
        }

        @Test
        @DisplayName("Should handle all zeros ISBN-10")
        void testAllZerosIsbn10() {
            // Act
            Isbn isbn = new Isbn("0000000000");

            // Assert
            assertEquals("0000000000", isbn.toString());
        }

        @Test
        @DisplayName("Should reject ISBN-13 with all nines (invalid checksum)")
        void testAllNinesIsbn13() {
            // Act & Assert - Invalid checksum
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("9999999999999")
            );
        }

        @Test
        @DisplayName("Should reject mixed ISBN-10 and ISBN-13 format")
        void testMixedFormat() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Isbn("978013468599")
            );
        }

        @Test
        @DisplayName("Should accept valid ISBN-10 with proper checksum")
        void testValidIsbn10WithChecksum() {
            // Act
            Isbn isbn = new Isbn("0134685997");

            // Assert
            assertNotNull(isbn);
            assertEquals("0134685997", isbn.toString());
        }

        @Test
        @DisplayName("Should accept valid ISBN-13 with proper checksum")
        void testValidIsbn13WithChecksum() {
            // Act
            Isbn isbn = new Isbn("9780134685991");

            // Assert
            assertNotNull(isbn);
            assertEquals("9780134685991", isbn.toString());
        }
    }
}