package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class TitleTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateValidTitle() {
            Title title = new Title("  Effective Java  ");
            assertEquals("Effective Java", title.toString());
        }

        @Test
        void shouldThrowWhenTitleIsNull() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new Title(null));
            assertEquals("Title cannot be null", ex.getMessage());
        }

        @Test
        void shouldThrowWhenTitleIsBlank() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new Title("   "));
            assertEquals("Title cannot be blank", ex.getMessage());
        }

        @Test
        void shouldThrowWhenTooLong() {
            String tooLong = "A".repeat(129);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new Title(tooLong));
            assertEquals("Title has a maximum of 128 characters", ex.getMessage());
        }

        @Test
        void shouldReturnStoredValue() {
            Title title = new Title("Clean Code");
            assertEquals("Clean Code", title.toString());
        }

        @Test
        void shouldCreateUsingProtectedConstructor() throws Exception {
            Title title = Title.class.getDeclaredConstructor().newInstance();
            assertNotNull(title);
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        @Test
        void shouldSetInternalFieldCorrectly() throws Exception {
            Title title = new Title("Refactoring");
            Field field = Title.class.getDeclaredField("title");
            field.setAccessible(true);
            String value = (String) field.get(title);
            assertEquals("Refactoring", value);
        }

        @Test
        void shouldHaveCorrectMaxLengthConstant() throws Exception {
            Title title = new Title("Test");
            Field field = Title.class.getDeclaredField("TITLE_MAX_LENGTH");
            field.setAccessible(true);
            int maxLength = field.getInt(title);
            assertEquals(128, maxLength);
        }
    }
}