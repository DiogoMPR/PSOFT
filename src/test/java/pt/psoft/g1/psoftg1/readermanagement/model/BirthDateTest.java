package pt.psoft.g1.psoftg1.readermanagement.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link BirthDate}.
 *
 * <p>This test class includes:
 * <ul>
 *     <li><b>Opaque-box tests</b> – test only external, public behavior
 *     without touching internals.</li>
 *     <li><b>Transparent-box tests</b> – use reflection to verify or
 *     manipulate internal state and private members.</li>
 * </ul>
 * </p>
 */
public class BirthDateTest {

    private BirthDate birthDate;

    @BeforeEach
    void setup() {
        birthDate = new BirthDate();
        // Inject a fixed minimum age (normally loaded from properties)
        ReflectionTestUtils.setField(birthDate, "minimumAge", 18);
    }
    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that a birth date string in the correct format creates
         * a valid {@link BirthDate} instance.
         */
        @Test
        void shouldCreateBirthDateFromValidString() {
            LocalDate now = LocalDate.now();
            int validYear = now.minusYears(20).getYear();
            String dateString = validYear + "-05-10";

            BirthDate bd = new BirthDate(dateString);
            ReflectionTestUtils.setField(bd, "minimumAge", 18);

            assertNotNull(bd.getBirthDate());
            assertEquals(LocalDate.of(validYear, 5, 10), bd.getBirthDate());
        }

        /**
         * Verifies that the string constructor throws an exception
         * when the format is invalid (not yyyy-MM-dd).
         */
        @Test
        void shouldThrowExceptionForInvalidFormat() {
            String invalidDate = "10/05/2000";
            assertThrows(IllegalArgumentException.class, () -> new BirthDate(invalidDate));
        }

        /**
         * Ensures that a user younger than the configured minimum age
         * triggers an {@link AccessDeniedException}.
         */
        @Test
        void shouldThrowAccessDeniedWhenUserIsTooYoung() {
            LocalDate now = LocalDate.now();
            int yearTooRecent = now.minusYears(10).getYear(); // younger than 18

            BirthDate bd = new BirthDate();
            ReflectionTestUtils.setField(bd, "minimumAge", 18);

            assertThrows(AccessDeniedException.class,
                    () -> ReflectionTestUtils.invokeMethod(bd, "setBirthDate", yearTooRecent, 5, 15));
        }

        /**
         * Checks that {@link BirthDate#toString()} returns the expected format.
         */
        @Test
        void shouldReturnStringInCorrectFormat() {
            LocalDate date = LocalDate.of(2000, 5, 10);
            BirthDate bd = new BirthDate();
            ReflectionTestUtils.setField(bd, "birthDate", date);

            String result = bd.toString();

            assertEquals("2000-5-10", result);
        }

        /**
         * Validates that constructing with separate year, month, and day works correctly.
         */
        @Test
        void shouldCreateBirthDateFromYearMonthDay() {
            LocalDate date = LocalDate.now().minusYears(25);
            BirthDate bd = new BirthDate();
            ReflectionTestUtils.setField(bd, "minimumAge", 18);
            ReflectionTestUtils.invokeMethod(bd, "setBirthDate",
                    date.getYear(), date.getMonthValue(), date.getDayOfMonth());

            assertEquals(date, bd.getBirthDate());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Tests direct access to private field {@code dateFormatRegexPattern}.
         */
        @Test
        void dateFormatRegexPattern_ShouldMatchValidDates() {
            String pattern = (String) ReflectionTestUtils.getField(birthDate, "dateFormatRegexPattern");
            assertTrue("1999-12-31".matches(pattern));
            assertFalse("31-12-1999".matches(pattern));
        }

        /**
         * Verifies that changing {@code minimumAge} via reflection affects validation logic.
         */
        @Test
        void minimumAgeField_ShouldInfluenceValidation() {
            ReflectionTestUtils.setField(birthDate, "minimumAge", 30);
            LocalDate tooRecent = LocalDate.now().minusYears(25);

            assertThrows(AccessDeniedException.class,
                    () -> ReflectionTestUtils.invokeMethod(birthDate, "setBirthDate",
                            tooRecent.getYear(), tooRecent.getMonthValue(), tooRecent.getDayOfMonth()));
        }

        /**
         * Ensures private method {@code setBirthDate} stores the correct date when valid.
         */
        @Test
        void setBirthDate_ShouldStoreValidDate() {
            LocalDate validDate = LocalDate.now().minusYears(40);
            ReflectionTestUtils.invokeMethod(birthDate, "setBirthDate",
                    validDate.getYear(), validDate.getMonthValue(), validDate.getDayOfMonth());

            LocalDate stored = (LocalDate) ReflectionTestUtils.getField(birthDate, "birthDate");
            assertEquals(validDate, stored);
        }

        /**
         * Ensures that internal field {@code birthDate} is not set
         * if the provided date violates the age rule.
         */
        @Test
        void setBirthDate_ShouldNotSetWhenTooYoung() {
            ReflectionTestUtils.setField(birthDate, "minimumAge", 18);
            LocalDate invalidDate = LocalDate.now().minusYears(10);

            assertThrows(AccessDeniedException.class,
                    () -> ReflectionTestUtils.invokeMethod(birthDate, "setBirthDate",
                            invalidDate.getYear(), invalidDate.getMonthValue(), invalidDate.getDayOfMonth()));

            assertNull(ReflectionTestUtils.getField(birthDate, "birthDate"));
        }
    }
}
