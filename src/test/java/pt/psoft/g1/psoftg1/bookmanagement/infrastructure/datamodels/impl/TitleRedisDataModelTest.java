package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TitleRedisDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateValidTitle() {
            TitleRedisDataModel model = new TitleRedisDataModel("A Great Book");
            assertEquals("A Great Book", model.toString());
        }

        @Test
        void shouldTrimWhitespaceInTitle() {
            TitleRedisDataModel model = new TitleRedisDataModel("   Title With Spaces   ");
            assertEquals("Title With Spaces", model.toString());
        }

        @Test
        void shouldThrowWhenTitleIsNull() {
            assertThrows(IllegalArgumentException.class, () -> new TitleRedisDataModel(null));
        }

        @Test
        void shouldThrowWhenTitleIsBlank() {
            assertThrows(IllegalArgumentException.class, () -> new TitleRedisDataModel("   "));
        }

        @Test
        void shouldThrowWhenTitleIsTooLong() {
            String tooLong = "A".repeat(129);
            assertThrows(IllegalArgumentException.class, () -> new TitleRedisDataModel(tooLong));
        }

        @Test
        void shouldAcceptTitleAtMaxLength() {
            String maxLengthTitle = "A".repeat(128);
            TitleRedisDataModel model = new TitleRedisDataModel(maxLengthTitle);
            assertEquals(maxLengthTitle, model.toString());
        }

        @Test
        void shouldAllowChangingToAnotherValidTitle() {
            TitleRedisDataModel model = new TitleRedisDataModel("Initial Title");
            model.setTitle("Updated Title");
            assertEquals("Updated Title", model.toString());
        }

        @Test
        void shouldThrowWhenSettingNullTitle() {
            TitleRedisDataModel model = new TitleRedisDataModel("Initial Title");
            assertThrows(IllegalArgumentException.class, () -> model.setTitle(null));
        }

        @Test
        void shouldThrowWhenSettingBlankTitle() {
            TitleRedisDataModel model = new TitleRedisDataModel("Some Title");
            assertThrows(IllegalArgumentException.class, () -> model.setTitle("   "));
        }

        @Test
        void shouldThrowWhenSettingTooLongTitle() {
            TitleRedisDataModel model = new TitleRedisDataModel("Initial");
            String tooLong = "B".repeat(129);
            assertThrows(IllegalArgumentException.class, () -> model.setTitle(tooLong));
        }

        @Test
        void toStringShouldReturnCurrentTitle() {
            TitleRedisDataModel model = new TitleRedisDataModel("Readable Title");
            assertEquals("Readable Title", model.toString());
        }

        @Test
        void protectedConstructorShouldAllowSubclass() {
            assertDoesNotThrow(() -> new DummyTitleModel());
        }

        // Helper subclass for testing protected constructor
        static class DummyTitleModel extends TitleRedisDataModel {
            DummyTitleModel() {
                super();
            }
        }
    }
}