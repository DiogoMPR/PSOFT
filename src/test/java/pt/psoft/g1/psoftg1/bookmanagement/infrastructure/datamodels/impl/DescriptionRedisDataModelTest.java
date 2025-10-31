package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

import static org.junit.jupiter.api.Assertions.*;

class DescriptionRedisDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateWithValidDescription() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel("A valid description");
            assertEquals("A valid description", model.toString());
        }

        @Test
        void shouldSanitizeHtmlDescription() {
            String htmlInput = "<b>Important</b> text";
            String sanitized = StringUtilsCustom.sanitizeHtml(htmlInput);

            DescriptionRedisDataModel model = new DescriptionRedisDataModel(htmlInput);

            assertEquals(sanitized, model.toString());
        }

        @Test
        void shouldThrowWhenDescriptionTooLong() {
            String tooLong = "A".repeat(4097);
            assertThrows(IllegalArgumentException.class, () -> new DescriptionRedisDataModel(tooLong));
        }

        @Test
        void shouldAcceptMaxLengthDescription() {
            String valid = "A".repeat(4096);
            DescriptionRedisDataModel model = new DescriptionRedisDataModel(valid);
            assertEquals(valid, model.toString());
        }

        @Test
        void shouldAllowUpdatingDescription() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel("Old text");
            model.setDescription("New valid text");
            assertEquals("New valid text", model.toString());
        }

        @Test
        void shouldSetDescriptionToNullWhenUpdatedToBlank() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel("Initial text");
            model.setDescription("   ");
            assertNull(model.toString());
        }

        @Test
        void shouldSanitizeHtmlWhenUpdated() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel("Old");
            model.setDescription("<script>alert('x')</script>");
            assertEquals(StringUtilsCustom.sanitizeHtml("<script>alert('x')</script>"), model.toString());
        }

        @Test
        void shouldThrowWhenUpdatedTooLong() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel("Valid text");
            String tooLong = "B".repeat(4097);
            assertThrows(IllegalArgumentException.class, () -> model.setDescription(tooLong));
        }

        @Test
        void shouldRemainNullIfSetToNull() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel(null);
            model.setDescription(null);
            assertNull(model.toString());
        }

        @Test
        void shouldOverwriteNullDescriptionWithValidOne() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel(null);
            model.setDescription("Recovered text");
            assertEquals("Recovered text", model.toString());
        }

        @Test
        void shouldKeepConsistentToStringAfterUpdates() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel("Start");
            model.setDescription("Middle");
            model.setDescription("End");
            assertEquals("End", model.toString());
        }

        @Test
        void shouldHandleProtectedConstructorViaSetter() {
            DescriptionRedisDataModel model = new DescriptionRedisDataModel();
            model.setDescription("Later text");
            assertEquals("Later text", model.toString());
        }

        @Test
        void shouldSanitizeNestedHtml() {
            String input = "<div><b>Hello</b><i>World</i></div>";
            String expected = StringUtilsCustom.sanitizeHtml(input);

            DescriptionRedisDataModel model = new DescriptionRedisDataModel(input);
            assertEquals(expected, model.toString());
        }

        @Test
        void shouldSupportMultilineDescription() {
            String multiLine = "Line 1\nLine 2\nLine 3";
            DescriptionRedisDataModel model = new DescriptionRedisDataModel(multiLine);
            assertEquals(multiLine, model.toString());
        }

        @Test
        void shouldPreserveNonBlankWhitespace() {
            String spaced = "  Some text  ";
            DescriptionRedisDataModel model = new DescriptionRedisDataModel(spaced);
            String sanitized = StringUtilsCustom.sanitizeHtml(spaced);
            assertEquals(sanitized, model.toString());
        }
    }
}