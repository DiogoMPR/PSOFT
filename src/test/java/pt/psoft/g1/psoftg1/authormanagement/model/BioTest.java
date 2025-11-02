/**
 * Unit tests for the Bio model class.
 *
 * Purpose:
 * - Verify Bio construction, validation rules, sanitization behavior and toString output.
 *
 * Test organization:
 * - OpaqueBoxTests (black-box): Focus on external behavior without knowledge of implementation details.
 *   - constructor_shouldStoreValidBio: Confirms the constructor stores a valid bio string.
 *   - setBio_shouldThrowExceptionWhenNull: Ensures setting null throws IllegalArgumentException with message
 *     "Bio cannot be null".
 *   - setBio_shouldThrowExceptionWhenBlank: Ensures setting a blank string throws IllegalArgumentException with
 *     message "Bio cannot be blank".
 *   - setBio_shouldThrowExceptionWhenExceedsMaxLength: Ensures strings longer than 4096 characters are rejected
 *     with message "Bio has a maximum of 4096 characters".
 *   - setBio_shouldSanitizeHtmlTags: Verifies HTML content is sanitized using StringUtilsCustom.sanitizeHtml.
 *   - toString_shouldReturnStoredBioText: Validates toString returns the stored bio text.
 *
 * - TransparentBoxTests (white-box/transparent): Inspect or manipulate behavior and internal state where useful.
 *   - setBio_shouldSanitizeHtmlTags: Confirms setBio sanitizes malicious HTML/script content.
 *   - setBio_shouldUpdateValueCorrectly: Verifies setBio updates the stored value as expected.
 *   - setBio_shouldThrowExceptionForNull/Blank/ExceedingMaxLength: Reiterate validation behavior and messages.
 *
 * Important details & assumptions:
 * - Validation messages are asserted verbatim in tests; changing messages will require test updates.
 * - Maximum allowed bio length is 4096 characters.
 * - Sanitization relies on StringUtilsCustom.sanitizeHtml; tests compare Bio output against that utility.
 *
 * See also:
 * - pt.psoft.g1.psoftg1.authormanagement.model.Bio
 * - pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom
 */
package pt.psoft.g1.psoftg1.authormanagement.model;


import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BioTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_shouldStoreValidBio() {
            Bio bio = new Bio("Software Engineer and Author");
            assertEquals("Software Engineer and Author", bio.toString());
        }

        @Test
        void setBio_shouldThrowExceptionWhenNull() {
            Bio bio = new Bio("Temporary bio");
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> bio.setBio(null)
            );
            assertEquals("Bio cannot be null", ex.getMessage());
        }

        @Test
        void setBio_shouldThrowExceptionWhenBlank() {
            Bio bio = new Bio("Old bio");
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> bio.setBio("   ")
            );
            assertEquals("Bio cannot be blank", ex.getMessage());
        }

        @Test
        void setBio_shouldThrowExceptionWhenExceedsMaxLength() {
            Bio bio = new Bio("Valid bio");
            String longBio = "a".repeat(4097);

            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> bio.setBio(longBio)
            );
            assertEquals("Bio has a maximum of 4096 characters", ex.getMessage());
        }

        @Test
        void setBio_shouldSanitizeHtmlTags() {
            // Arrange
            String htmlBio = "<b>Hello</b> World!";
            String expectedSanitized = StringUtilsCustom.sanitizeHtml(htmlBio);

            // Act
            Bio bio = new Bio(htmlBio);

            // Assert
            assertEquals(expectedSanitized, bio.toString());
        }

        @Test
        void toString_shouldReturnStoredBioText() {
            Bio bio = new Bio("Author of multiple publications");
            assertEquals("Author of multiple publications", bio.toString());
        }

        // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
        @Nested
        class TransparentBoxTests {

            @Test
            void setBio_shouldSanitizeHtmlTags() {
                String input = "<script>alert('XSS')</script> Clean bio";
                String sanitized = StringUtilsCustom.sanitizeHtml(input);
                Bio bio = new Bio("Safe content");
                bio.setBio(input);
                assertEquals(sanitized, bio.toString());
            }

            @Test
            void setBio_shouldUpdateValueCorrectly() {
                Bio bio = new Bio("Original Bio");
                bio.setBio("Updated Bio");
                assertEquals("Updated Bio", bio.toString());
            }

            @Test
            void setBio_shouldThrowExceptionForNull() {
                Bio bio = new Bio("Valid");
                Exception ex = assertThrows(IllegalArgumentException.class, () -> bio.setBio(null));
                assertEquals("Bio cannot be null", ex.getMessage());
            }

            @Test
            void setBio_shouldThrowExceptionForBlank() {
                Bio bio = new Bio("Valid");
                Exception ex = assertThrows(IllegalArgumentException.class, () -> bio.setBio(" "));
                assertEquals("Bio cannot be blank", ex.getMessage());
            }

            @Test
            void setBio_shouldThrowExceptionForExceedingMaxLength() {
                Bio bio = new Bio("Short bio");
                String tooLong = "x".repeat(4097);
                Exception ex = assertThrows(IllegalArgumentException.class, () -> bio.setBio(tooLong));
                assertEquals("Bio has a maximum of 4096 characters", ex.getMessage());
            }
        }
    }
}