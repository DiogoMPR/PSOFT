package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

import static org.junit.jupiter.api.Assertions.*;

class DescriptionSQLDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateWithValidDescription() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel("A valid description");
            assertEquals("A valid description", model.toString());
        }

        @Test
        void shouldSanitizeHtmlContent() {
            String htmlInput = "<b>Bold</b> text";
            String expected = StringUtilsCustom.sanitizeHtml(htmlInput);
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(htmlInput);
            assertEquals(expected, model.toString());
        }

        @Test
        void shouldThrowWhenTooLong() {
            String tooLong = "A".repeat(4097);
            assertThrows(IllegalArgumentException.class, () -> new DescriptionSQLDataModel(tooLong));
        }

        @Test
        void shouldAcceptMaxLength() {
            String valid = "A".repeat(4096);
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(valid);
            assertEquals(valid, model.toString());
        }

        @Test
        void shouldAllowValidUpdate() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel("Old");
            model.setDescription("New valid");
            assertEquals("New valid", model.toString());
        }

        @Test
        void shouldNullifyOnBlankUpdate() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel("Something");
            model.setDescription("   ");
            assertNull(model.toString());
        }

        @Test
        void shouldThrowWhenUpdatedTooLong() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel("Valid");
            String tooLong = "B".repeat(4097);
            assertThrows(IllegalArgumentException.class, () -> model.setDescription(tooLong));
        }

        @Test
        void shouldAcceptNullThenValid() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(null);
            model.setDescription("Now valid");
            assertEquals("Now valid", model.toString());
        }

        @Test
        void shouldSanitizeOnUpdate() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel("Initial");
            String html = "<i>Italic</i>";
            model.setDescription(html);
            assertEquals(StringUtilsCustom.sanitizeHtml(html), model.toString());
        }

        @Test
        void shouldRemainNullWhenSetNullAgain() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(null);
            model.setDescription(null);
            assertNull(model.toString());
        }

        @Test
        void shouldHandleMultilineDescriptions() {
            String multiLine = "Line 1\nLine 2\nLine 3";
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(multiLine);
            assertEquals(multiLine, model.toString());
        }

        @Test
        void shouldPreserveMeaningfulWhitespace() {
            String spaced = "  Hello World  ";
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(spaced);
            String expected = StringUtilsCustom.sanitizeHtml(spaced);
            assertEquals(expected, model.toString());
        }

        @Test
        void shouldSanitizeNestedHtml() {
            String nested = "<div><b>Hello</b><i>World</i></div>";
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(nested);
            assertEquals(StringUtilsCustom.sanitizeHtml(nested), model.toString());
        }

        @Test
        void shouldKeepConsistentToStringAfterMultipleChanges() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel("First");
            model.setDescription("Second");
            model.setDescription("Third");
            assertEquals("Third", model.toString());
        }

        @Test
        void shouldAllowNoArgConstructionThenSet() {
            DescriptionSQLDataModel model = new DescriptionSQLDataModel();
            model.setDescription("Later text");
            assertEquals("Later text", model.toString());
        }

        @Test
        void shouldHandleMixedContent() {
            String mixed = "Plain <b>bold</b> text";
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(mixed);
            assertEquals(StringUtilsCustom.sanitizeHtml(mixed), model.toString());
        }

        @Test
        void shouldHandleEmptyAfterSanitize() {
            String input = "<p></p>";
            String expected = StringUtilsCustom.sanitizeHtml(input);
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(input);
            assertEquals(expected, model.toString());
        }

        @Test
        void shouldHandleRepeatedSanitization() {
            String html = "<b>Bold</b>";
            DescriptionSQLDataModel model = new DescriptionSQLDataModel(html);
            model.setDescription(html);
            assertEquals(StringUtilsCustom.sanitizeHtml(html), model.toString());
        }
    }
}