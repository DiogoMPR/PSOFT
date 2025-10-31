package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

class DescriptionTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateValidDescription() {
            String input = "<b>Book Description</b>";
            String sanitized = "Book Description";

            try (MockedStatic<StringUtilsCustom> mocked = mockStatic(StringUtilsCustom.class)) {
                mocked.when(() -> StringUtilsCustom.sanitizeHtml(input)).thenReturn(sanitized);

                Description description = new Description(input);

                assertEquals(sanitized, description.toString());
                mocked.verify(() -> StringUtilsCustom.sanitizeHtml(input));
            }
        }

        @Test
        void shouldSetNullWhenBlank() {
            Description description = new Description("   ");
            assertNull(description.toString());
        }

        @Test
        void shouldThrowWhenTooLong() {
            String longDesc = "A".repeat(4097);
            assertThrows(IllegalArgumentException.class, () -> new Description(longDesc));
        }

        @Test
        void shouldAcceptNullInput() {
            Description description = new Description(null);
            assertNull(description.toString());
        }

        @Test
        void shouldReturnDescriptionText() {
            Description description = new Description("Readable text");
            assertEquals("Readable text", description.toString());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        @Test
        void shouldModifyInternalField() throws Exception {
            Description description = new Description("First");
            description.setDescription("Updated");

            var field = Description.class.getDeclaredField("description");
            field.setAccessible(true);
            String value = (String) field.get(description);

            assertEquals("Updated", value);
        }

        @Test
        void shouldAllowProtectedConstructorUsage() throws Exception {
            Description description = Description.class.getDeclaredConstructor().newInstance();

            var field = Description.class.getDeclaredField("description");
            field.setAccessible(true);
            assertNull(field.get(description));
        }

        @Test
        void shouldSetNullInternallyWhenBlank() throws Exception {
            Description description = new Description("initial");
            description.setDescription("  ");

            var field = Description.class.getDeclaredField("description");
            field.setAccessible(true);
            assertNull(field.get(description));
        }

        @Test
        void shouldSanitizeInternally() throws Exception {
            String dirty = "<i>Dirty</i>";
            String clean = "Dirty";

            try (MockedStatic<StringUtilsCustom> mocked = mockStatic(StringUtilsCustom.class)) {
                mocked.when(() -> StringUtilsCustom.sanitizeHtml(dirty)).thenReturn(clean);

                Description description = new Description(dirty);

                var field = Description.class.getDeclaredField("description");
                field.setAccessible(true);
                String value = (String) field.get(description);

                assertEquals(clean, value);
                mocked.verify(() -> StringUtilsCustom.sanitizeHtml(dirty));
            }
        }
    }
}