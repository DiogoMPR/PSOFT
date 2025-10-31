package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsbnSQLDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateValidIsbn13() {
            IsbnSQLDataModel model = new IsbnSQLDataModel("9780306406157");
            assertEquals("9780306406157", model.toString());
        }

        @Test
        void shouldCreateValidIsbn10() {
            IsbnSQLDataModel model = new IsbnSQLDataModel("0306406152");
            assertEquals("0306406152", model.toString());
        }

        @Test
        void shouldThrowWhenIsbnIsNull() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel(null));
        }

        @Test
        void shouldThrowWhenIsbnHasInvalidLength() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("123456789")); // too short
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("12345678901234")); // too long
        }

        @Test
        void shouldThrowWhenIsbn10HasInvalidCharacters() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("ABCDEFGHIJ"));
        }

        @Test
        void shouldThrowWhenIsbn13HasInvalidCharacters() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("97803064061AB"));
        }

        @Test
        void shouldThrowWhenIsbn10FailsCheckDigit() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("0306406153")); // incorrect check digit
        }

        @Test
        void shouldThrowWhenIsbn13FailsCheckDigit() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("9780306406158")); // invalid checksum
        }

        @Test
        void shouldRejectIsbn10WithLowercaseX() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("030640615x"));
        }

        @Test
        void shouldRejectIsbn13WithNonNumericCharacters() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnSQLDataModel("978030640615A"));
        }

        @Test
        void toStringShouldReturnIsbnValue() {
            IsbnSQLDataModel model = new IsbnSQLDataModel("9780306406157");
            assertEquals("9780306406157", model.toString());
        }

        @Test
        void protectedConstructorShouldAllowSubclasses() {
            // Verifies the no-arg constructor does not throw (though protected)
            assertDoesNotThrow(() -> new DummyIsbnModel());
        }

        // Helper subclass to test protected constructor accessibility
        static class DummyIsbnModel extends IsbnSQLDataModel {
            DummyIsbnModel() {
                super();
            }
        }
    }
}