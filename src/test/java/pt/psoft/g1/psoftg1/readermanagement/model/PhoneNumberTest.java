package pt.psoft.g1.psoftg1.readermanagement.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link PhoneNumber} class.
 *
 * <p>
 * These tests include:
 * <ul>
 *   <li><b>Opaque-box tests</b>: verifying external behavior (inputs and outputs).</li>
 *   <li><b>Transparent-box tests</b>: inspecting and manipulating internal state when needed.</li>
 * </ul>
 * </p>
 */
public class PhoneNumberTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that a valid phone number starting with '9' and 9 digits long
         * is accepted and returned correctly by {@link PhoneNumber#toString()}.
         */
        @Test
        void shouldCreateValidPhoneNumberStartingWith9() {
            PhoneNumber phoneNumber = new PhoneNumber("912345678");
            assertEquals("912345678", phoneNumber.toString());
        }

        /**
         * Tests that a valid phone number starting with '2' and 9 digits long
         * is accepted and returned correctly.
         */
        @Test
        void shouldCreateValidPhoneNumberStartingWith2() {
            PhoneNumber phoneNumber = new PhoneNumber("234567890");
            assertEquals("234567890", phoneNumber.toString());
        }

        /**
         * Tests that creating a phone number with fewer than 9 digits throws an exception.
         */
        @Test
        void shouldRejectPhoneNumberWithLessThan9Digits() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new PhoneNumber("91234567"));
            assertTrue(exception.getMessage().contains("Phone number is not valid"));
        }

        /**
         * Tests that creating a phone number with more than 9 digits throws an exception.
         */
        @Test
        void shouldRejectPhoneNumberWithMoreThan9Digits() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new PhoneNumber("9123456789"));
            assertTrue(exception.getMessage().contains("Phone number is not valid"));
        }

        /**
         * Tests that creating a phone number that does not start with '9' or '2'
         * throws an exception.
         */
        @Test
        void shouldRejectPhoneNumberStartingWithInvalidDigit() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new PhoneNumber("712345678"));
            assertTrue(exception.getMessage().contains("Phone number is not valid"));
        }

        /**
         * Tests that the string representation matches the internal phone number.
         */
        @Test
        void toString_ShouldReturnPhoneNumberString() {
            PhoneNumber phoneNumber = new PhoneNumber("923456789");
            assertEquals("923456789", phoneNumber.toString());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        private PhoneNumber phoneNumber;

        @BeforeEach
        void setUp() {
            phoneNumber = new PhoneNumber();
        }

        /**
         * Verifies internal state assignment through reflection when a valid number is set.
         */
        @Test
        void shouldSetInternalField_WhenValidNumberProvided() {
            ReflectionTestUtils.invokeMethod(phoneNumber, "setPhoneNumber", "934567890");
            String internalValue = (String) ReflectionTestUtils.getField(phoneNumber, "phoneNumber");
            assertEquals("934567890", internalValue);
        }

        /**
         * Ensures that invoking the private setter with an invalid number throws an exception.
         */
        @Test
        void shouldThrowException_WhenInvalidNumberProvidedThroughReflection() {
            assertThrows(IllegalArgumentException.class,
                    () -> ReflectionTestUtils.invokeMethod(phoneNumber, "setPhoneNumber", "13456789"));
        }

        /**
         * Confirms that the internal state remains unchanged after an invalid assignment attempt.
         */
        @Test
        void shouldNotModifyInternalState_WhenInvalidNumberProvided() {
            ReflectionTestUtils.setField(phoneNumber, "phoneNumber", "934567890");
            try {
                ReflectionTestUtils.invokeMethod(phoneNumber, "setPhoneNumber", "13456789");
            } catch (Exception ignored) {}

            String internalValue = (String) ReflectionTestUtils.getField(phoneNumber, "phoneNumber");
            assertEquals("934567890", internalValue, "Phone number should remain unchanged after invalid input.");
        }
    }
}
