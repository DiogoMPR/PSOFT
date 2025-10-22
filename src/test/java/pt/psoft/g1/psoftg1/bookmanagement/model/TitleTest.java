package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Transparent-Box Tests for {@link Title}
 * 
 * <p>Tests internal state, validation rules, and value object behavior.</p>
 * 
 * <p><b>SUT:</b> {@link Title} (Domain Value Object)</p>
 */
@DisplayName("Title - Transparent-Box Domain Tests")
class TitleTest {

    // ==================== CREATION & VALIDATION ====================
    @Nested
    @DisplayName("Creation and Validation")
    class CreationAndValidation {

        @Test
        @DisplayName("Should create title with valid value")
        void testCreateValidTitle() {
            // Act
            Title title = new Title("Valid Title");

            // Assert
            assertNotNull(title);
            assertEquals("Valid Title", title.toString());
        }

        @Test
        @DisplayName("Should throw exception when title is null")
        void testCreateTitleWithNull() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Title(null)
            );
            assertEquals("Title cannot be null", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when title is blank")
        void testCreateTitleWithBlank() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Title("   ")
            );
            assertEquals("Title cannot be blank", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when title is empty")
        void testCreateTitleWithEmpty() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Title("")
            );
            assertEquals("Title cannot be blank", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when title exceeds maximum length")
        void testCreateTitleTooLong() {
            // Arrange
            String tooLongTitle = "A".repeat(129);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Title(tooLongTitle)
            );
            assertEquals("Title has a maximum of 128 characters", exception.getMessage());
        }

        @Test
        @DisplayName("Should accept title at maximum length boundary")
        void testCreateTitleAtMaxLength() {
            // Arrange
            String maxLengthTitle = "A".repeat(128);

            // Act
            Title title = new Title(maxLengthTitle);

            // Assert
            assertEquals(128, title.toString().length());
        }

        @Test
        @DisplayName("Should accept title with minimum length")
        void testCreateTitleMinLength() {
            // Act
            Title title = new Title("A");

            // Assert
            assertEquals("A", title.toString());
        }

        @Test
        @DisplayName("Should strip leading and trailing whitespace")
        void testTrimWhitespace() {
            // Act
            Title title = new Title("  Title with spaces  ");

            // Assert
            assertEquals("Title with spaces", title.toString());
        }

        @Test
        @DisplayName("Should preserve internal whitespace")
        void testPreserveInternalWhitespace() {
            // Act
            Title title = new Title("Book   Title   With   Spaces");

            // Assert
            assertEquals("Book   Title   With   Spaces", title.toString());
        }

        @Test
        @DisplayName("Should accept special characters")
        void testSpecialCharacters() {
            // Act
            Title title = new Title("Book: Chapter #1 (Part I) - The Beginning!");

            // Assert
            assertEquals("Book: Chapter #1 (Part I) - The Beginning!", title.toString());
        }

        @Test
        @DisplayName("Should accept Unicode characters")
        void testUnicodeCharacters() {
            // Act
            Title title = new Title("Título em Português: José María");

            // Assert
            assertEquals("Título em Português: José María", title.toString());
        }

        @Test
        @DisplayName("Should accept numbers in title")
        void testNumbersInTitle() {
            // Act
            Title title = new Title("2001: A Space Odyssey");

            // Assert
            assertEquals("2001: A Space Odyssey", title.toString());
        }
    }

    // ==================== VALUE OBJECT BEHAVIOR ====================
    @Nested
    @DisplayName("Value Object Behavior")
    class ValueObjectBehavior {

        @Test
        @DisplayName("Should have same string representation when titles are the same")
        void testEqualityWithSameTitle() {
            // Arrange
            Title title1 = new Title("Same Title");
            Title title2 = new Title("Same Title");

            // Assert - Title não implementa equals/hashCode, compara por toString
            assertEquals(title1.toString(), title2.toString());
        }

        @Test
        @DisplayName("Should not have same string when titles differ")
        void testInequalityWithDifferentTitles() {
            // Arrange
            Title title1 = new Title("Title One");
            Title title2 = new Title("Title Two");

            // Assert
            assertNotEquals(title1.toString(), title2.toString());
        }

        @Test
        @DisplayName("Should have same string representation after whitespace normalization")
        void testEqualityAfterTrimming() {
            // Arrange
            Title title1 = new Title("  Trimmed Title  ");
            Title title2 = new Title("Trimmed Title");

            // Assert
            assertEquals(title1.toString(), title2.toString());
        }

        @Test
        @DisplayName("Should not be equal to null")
        void testNotEqualToNull() {
            // Arrange
            Title title = new Title("Title");

            // Assert
            assertNotEquals(null, title);
        }

        @Test
        @DisplayName("Should not be equal to different type")
        void testNotEqualToDifferentType() {
            // Arrange
            Title title = new Title("Title");
            String string = "Title";

            // Assert
            assertNotEquals(title, string);
        }

        @Test
        @DisplayName("Should be equal to itself")
        void testReflexiveEquality() {
            // Arrange
            Title title = new Title("Title");

            // Assert
            assertEquals(title, title);
        }

        @Test
        @DisplayName("Should have same string representation - symmetric")
        void testSymmetricEquality() {
            // Arrange
            Title title1 = new Title("Title");
            Title title2 = new Title("Title");

            // Assert
            assertEquals(title1.toString(), title2.toString());
            assertEquals(title2.toString(), title1.toString());
        }

        @Test
        @DisplayName("Should have same string representation - transitive")
        void testTransitiveEquality() {
            // Arrange
            Title title1 = new Title("Title");
            Title title2 = new Title("Title");
            Title title3 = new Title("Title");

            // Assert
            assertEquals(title1.toString(), title2.toString());
            assertEquals(title2.toString(), title3.toString());
            assertEquals(title1.toString(), title3.toString());
        }

        @Test
        @DisplayName("Should have consistent hashCode")
        void testConsistentHashCode() {
            // Arrange
            Title title = new Title("Title");
            int hash1 = title.hashCode();
            int hash2 = title.hashCode();

            // Assert
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("Should return title string from toString")
        void testToString() {
            // Arrange
            Title title = new Title("Test Title");

            // Assert
            assertEquals("Test Title", title.toString());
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
            Title title = new Title("Original Title");
            String originalValue = title.toString();

            // Assert - No way to modify after creation
            assertEquals("Original Title", title.toString());
            assertEquals(originalValue, title.toString());
        }

        @Test
        @DisplayName("Should create new instance for different value")
        void testNewInstanceForDifferentValue() {
            // Arrange
            Title title1 = new Title("Title One");
            Title title2 = new Title("Title Two");

            // Assert
            assertNotSame(title1, title2);
            assertNotEquals(title1.toString(), title2.toString());
        }
    }

    // ==================== EDGE CASES ====================
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle single character title")
        void testSingleCharacter() {
            // Act
            Title title = new Title("A");

            // Assert
            assertEquals("A", title.toString());
            assertEquals(1, title.toString().length());
        }

        @Test
        @DisplayName("Should handle title with only spaces becomes invalid")
        void testOnlySpaces() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Title("     ")
            );
        }

        @Test
        @DisplayName("Should handle emoji characters")
        void testEmojiCharacters() {
            // Act
            Title title = new Title("Book Title 📚");

            // Assert
            assertTrue(title.toString().contains("📚"));
        }

        @Test
        @DisplayName("Should handle newline characters")
        void testNewlineCharacters() {
            // Act
            Title title = new Title("Title\nWith\nNewlines");

            // Assert
            assertEquals("Title\nWith\nNewlines", title.toString());
        }

        @Test
        @DisplayName("Should handle tab characters")
        void testTabCharacters() {
            // Act
            Title title = new Title("Title\tWith\tTabs");

            // Assert
            assertEquals("Title\tWith\tTabs", title.toString());
        }

        @Test
        @DisplayName("Should reject very long title that exceeds limit")
        void testVeryLongValidTitle() {
            // Arrange
            String longTitle = "A".repeat(129); // 129 > 128

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Title(longTitle)
            );
        }

        @Test
        @DisplayName("Should handle title with multiple consecutive spaces")
        void testMultipleConsecutiveSpaces() {
            // Act
            Title title = new Title("Title    With    Many    Spaces");

            // Assert
            assertEquals("Title    With    Many    Spaces", title.toString());
        }

        @Test
        @DisplayName("Should handle all uppercase title")
        void testAllUppercase() {
            // Act
            Title title = new Title("ALL UPPERCASE TITLE");

            // Assert
            assertEquals("ALL UPPERCASE TITLE", title.toString());
        }

        @Test
        @DisplayName("Should handle all lowercase title")
        void testAllLowercase() {
            // Act
            Title title = new Title("all lowercase title");

            // Assert
            assertEquals("all lowercase title", title.toString());
        }

        @Test
        @DisplayName("Should handle mixed case title")
        void testMixedCase() {
            // Act
            Title title = new Title("MiXeD CaSe TiTlE");

            // Assert
            assertEquals("MiXeD CaSe TiTlE", title.toString());
        }
    }
}