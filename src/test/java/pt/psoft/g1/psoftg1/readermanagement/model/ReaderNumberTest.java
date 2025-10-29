package pt.psoft.g1.psoftg1.readermanagement.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link ReaderNumber} class.
 *
 * <p>
 * This class verifies both the external behavior (opaque-box tests)
 * and the internal state (transparent-box tests) of the {@link ReaderNumber} class.
 * </p>
 */
class ReaderNumberTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that creating a {@link ReaderNumber} with an explicit year and number
         * results in the correct string representation.
         */
        @Test
        void shouldCreateReaderNumberWithExplicitYearAndNumber() {
            ReaderNumber readerNumber = new ReaderNumber(2024, 15);
            assertEquals("2024/15", readerNumber.toString());
        }

        /**
         * Tests that creating a {@link ReaderNumber} with only the number
         * automatically uses the current year.
         */
        @Test
        void shouldUseCurrentYearWhenOnlyNumberProvided() {
            int currentYear = LocalDate.now().getYear();
            ReaderNumber readerNumber = new ReaderNumber(50);
            assertEquals(currentYear + "/50", readerNumber.toString());
        }

        /**
         * Tests that two ReaderNumbers created with the same year and number
         * have identical string representations.
         */
        @Test
        void shouldReturnEqualStringRepresentationForSameValues() {
            ReaderNumber r1 = new ReaderNumber(2023, 10);
            ReaderNumber r2 = new ReaderNumber(2023, 10);
            assertEquals(r1.toString(), r2.toString());
        }

        /**
         * Tests that the string format always follows "year/number".
         */
        @Test
        void shouldAlwaysFollowYearSlashNumberFormat() {
            ReaderNumber readerNumber = new ReaderNumber(2025, 123);
            assertTrue(readerNumber.toString().matches("\\d{4}/\\d+"),
                    "Reader number format must match 'YYYY/number'");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        private ReaderNumber readerNumber;

        @BeforeEach
        void setUp() {
            readerNumber = new ReaderNumber();
        }

        /**
         * Tests setting the internal field via reflection and verifying its value.
         */
        @Test
        void shouldSetInternalReaderNumberFieldViaReflection() {
            ReflectionTestUtils.setField(readerNumber, "readerNumber", "2023/99");
            String internalValue = (String) ReflectionTestUtils.getField(readerNumber, "readerNumber");
            assertEquals("2023/99", internalValue);
        }

        /**
         * Tests that creating a new ReaderNumber with the current year and a specific number
         * correctly assigns the internal field.
         */
        @Test
        void shouldAssignReaderNumberFieldOnConstruction() {
            int currentYear = LocalDate.now().getYear();
            ReaderNumber rn = new ReaderNumber(42);
            String expectedValue = currentYear + "/42";
            String actualValue = (String) ReflectionTestUtils.getField(rn, "readerNumber");
            assertEquals(expectedValue, actualValue);
        }

        /**
         * Ensures that the internal reader number field is not null after valid initialization.
         */
        @Test
        void internalFieldShouldNotBeNullAfterInitialization() {
            ReaderNumber rn = new ReaderNumber(2022, 5);
            assertNotNull(ReflectionTestUtils.getField(rn, "readerNumber"));
        }
    }
}