package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TitleSQLDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateValidTitle() {
            TitleSQLDataModel model = new TitleSQLDataModel("Clean Code");
            assertEquals("Clean Code", model.toString());
        }

        @Test
        void shouldTrimWhitespaceInTitle() {
            TitleSQLDataModel model = new TitleSQLDataModel("   The Pragmatic Programmer   ");
            assertEquals("The Pragmatic Programmer", model.toString());
        }

        @Test
        void shouldThrowWhenTitleIsNull() {
            assertThrows(IllegalArgumentException.class, () -> new TitleSQLDataModel(null));
        }

        @Test
        void shouldThrowWhenTitleIsBlank() {
            assertThrows(IllegalArgumentException.class, () -> new TitleSQLDataModel("   "));
        }

        @Test
        void shouldThrowWhenTitleExceedsMaxLength() {
            String tooLong = "A".repeat(129);
            assertThrows(IllegalArgumentException.class, () -> new TitleSQLDataModel(tooLong));
        }

        @Test
        void shouldAcceptTitleAtMaxLength() {
            String maxLengthTitle = "B".repeat(128);
            TitleSQLDataModel model = new TitleSQLDataModel(maxLengthTitle);
            assertEquals(maxLengthTitle, model.toString());
        }

        @Test
        void shouldAllowSettingValidTitle() {
            TitleSQLDataModel model = new TitleSQLDataModel("Initial Title");
            model.setTitle("Updated Title");
            assertEquals("Updated Title", model.toString());
        }

        @Test
        void shouldThrowWhenSettingNullTitle() {
            TitleSQLDataModel model = new TitleSQLDataModel("Initial Title");
            assertThrows(IllegalArgumentException.class, () -> model.setTitle(null));
        }

        @Test
        void shouldThrowWhenSettingBlankTitle() {
            TitleSQLDataModel model = new TitleSQLDataModel("Initial Title");
            assertThrows(IllegalArgumentException.class, () -> model.setTitle("   "));
        }

        @Test
        void shouldThrowWhenSettingTooLongTitle() {
            TitleSQLDataModel model = new TitleSQLDataModel("Initial");
            String tooLong = "A".repeat(129);
            assertThrows(IllegalArgumentException.class, () -> model.setTitle(tooLong));
        }

        @Test
        void toStringShouldReturnCurrentTitle() {
            TitleSQLDataModel model = new TitleSQLDataModel("Domain-Driven Design");
            assertEquals("Domain-Driven Design", model.toString());
        }

        @Test
        void protectedConstructorShouldAllowSubclassInstantiation() {
            assertDoesNotThrow(DummySQLTitle::new);
        }

        static class DummySQLTitle extends TitleSQLDataModel {
            DummySQLTitle() {
                super();
            }
        }
    }
}