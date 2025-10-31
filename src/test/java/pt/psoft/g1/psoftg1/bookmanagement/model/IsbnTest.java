package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.*;

class IsbnTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void shouldCreateValidIsbn13() {
            Isbn isbn = new Isbn("9780306406157");
            assertEquals("9780306406157", isbn.toString());
        }

        @Test
        void shouldCreateValidIsbn10() {
            Isbn isbn = new Isbn("0306406152");
            assertEquals("0306406152", isbn.toString());
        }

        @Test
        void shouldThrowWhenNull() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new Isbn(null));
            assertEquals("Isbn cannot be null", ex.getMessage());
        }

        @Test
        void shouldThrowWhenInvalidLength() {
            assertThrows(IllegalArgumentException.class, () -> new Isbn("123"));
        }

        @Test
        void shouldThrowWhenInvalidIsbn13() {
            assertThrows(IllegalArgumentException.class, () -> new Isbn("9780306406158"));
        }

        @Test
        void shouldThrowWhenInvalidIsbn10() {
            assertThrows(IllegalArgumentException.class, () -> new Isbn("0306406153"));
        }

        @Test
        void shouldCreateUsingProtectedConstructor() throws Exception {
            Isbn isbn = Isbn.class.getDeclaredConstructor().newInstance();
            assertNotNull(isbn);
        }

        @Test void shouldReturnStoredValue() {
            Isbn isbn = new Isbn("9780306406157");
            assertEquals("9780306406157", isbn.toString());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        @Test
        void shouldStoreInternalValue() throws Exception {
            Isbn isbn = new Isbn("9780306406157");

            Field f = Isbn.class.getDeclaredField("isbn");
            f.setAccessible(true);
            String value = (String) f.get(isbn);

            assertEquals("9780306406157", value);
        }

        @Test
        void shouldValidateIsbn13Internally() throws Exception {
            var method = Isbn.class.getDeclaredMethod("isValidIsbn13", String.class);
            method.setAccessible(true);
            assertTrue((Boolean) method.invoke(null, "9780306406157"));
            assertFalse((Boolean) method.invoke(null, "9780306406158"));
        }

        @Test
        void shouldValidateIsbn10Internally() throws Exception {
            var method = Isbn.class.getDeclaredMethod("isValidIsbn10", String.class);
            method.setAccessible(true);
            assertTrue((Boolean) method.invoke(null, "0306406152"));
            assertFalse((Boolean) method.invoke(null, "0306406153"));
        }

        @Test
        void shouldDelegateCorrectlyBetween10And13() throws Exception {
            var method = Isbn.class.getDeclaredMethod("isValidIsbn", String.class);
            method.setAccessible(true);

            assertTrue((Boolean) method.invoke(null, "0306406152"));
            assertTrue((Boolean) method.invoke(null, "9780306406157"));
        }

        @Test
        void shouldThrowWhenNullInternally() throws Exception {
            var method = Isbn.class.getDeclaredMethod("isValidIsbn", String.class);
            method.setAccessible(true);

            assertThrows(InvocationTargetException.class, () -> method.invoke(null, new Object[]{null}));
        }
    }
}