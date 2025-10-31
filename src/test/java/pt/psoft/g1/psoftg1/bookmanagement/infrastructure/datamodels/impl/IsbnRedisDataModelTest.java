package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsbnRedisDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateValidIsbn13() {
            IsbnRedisDataModel isbn = new IsbnRedisDataModel("9780306406157");
            assertEquals("9780306406157", isbn.toString());
        }

        @Test
        void shouldCreateValidIsbn10() {
            IsbnRedisDataModel isbn = new IsbnRedisDataModel("0306406152");
            assertEquals("0306406152", isbn.toString());
        }

        @Test
        void shouldAcceptIsbn10WithX() {
            IsbnRedisDataModel isbn = new IsbnRedisDataModel("048665088X");
            assertEquals("048665088X", isbn.toString());
        }

        @Test
        void shouldThrowWhenIsbnIsNull() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new IsbnRedisDataModel(null)
            );
            assertEquals("Isbn cannot be null", ex.getMessage());
        }

        @Test
        void shouldThrowInvalidChecksumIsbn13() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnRedisDataModel("9780306406158"));
        }

        @Test
        void shouldThrowInvalidCharactersIsbn13() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnRedisDataModel("97803064O6157")); // 'O' instead of zero
        }

        @Test
        void shouldThrowInvalidLengthIsbn13() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnRedisDataModel("97803064061"));
        }

        @Test
        void shouldThrowInvalidFormatIsbn10() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnRedisDataModel("03064A6152"));
        }

        @Test
        void shouldThrowInvalidChecksumIsbn10() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnRedisDataModel("0306406153"));
        }

        @Test
        void shouldReturnStringRepresentation() {
            String value = "9780306406157";
            IsbnRedisDataModel isbn = new IsbnRedisDataModel(value);
            assertEquals(value, isbn.toString());
        }

        @Test
        void shouldAllowProtectedConstructorUse() throws Exception {
            IsbnRedisDataModel isbn = IsbnRedisDataModel.class.getDeclaredConstructor().newInstance();
            isbn.setIsbn("9780306406157");
            assertEquals("9780306406157", isbn.getIsbn());
        }

        @Test
        void shouldHandleIsbn13ChecksumZero() {
            IsbnRedisDataModel isbn = new IsbnRedisDataModel("9781861972712");
            assertEquals("9781861972712", isbn.toString());
        }

        @Test
        void shouldRejectTooShortIsbn() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnRedisDataModel("12345"));
        }

        @Test
        void shouldRejectTooLongIsbn() {
            assertThrows(IllegalArgumentException.class, () -> new IsbnRedisDataModel("12345678901234"));
        }

        @Test
        void shouldAcceptValidIsbn10CheckDigit() {
            IsbnRedisDataModel isbn = new IsbnRedisDataModel("097522980X");
            assertEquals("097522980X", isbn.toString());
        }

        @Test
        void shouldAcceptAnotherValidIsbn13() {
            IsbnRedisDataModel isbn = new IsbnRedisDataModel("9780134685991");
            assertEquals("9780134685991", isbn.toString());
        }
    }
}