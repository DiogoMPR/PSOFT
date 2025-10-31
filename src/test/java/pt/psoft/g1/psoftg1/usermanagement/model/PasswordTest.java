package pt.psoft.g1.psoftg1.usermanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Tests that a valid password meeting the required format
         * (at least 8 characters, 1 uppercase, 1 lowercase, and 1 number or special character)
         * is accepted and does not throw an exception.
         */
        @Test
        void shouldCreatePasswordWhenValid() {
            assertDoesNotThrow(() -> new Password("Valid123!"),
                    "A valid password should not throw an exception");
        }

        /**
         * Tests that creating a Password with a null value throws an IllegalArgumentException.
         */
        @Test
        void shouldThrowExceptionWhenPasswordIsNull() {
            Exception exception = assertThrows(IllegalArgumentException.class, () -> new Password(null));
            assertTrue(exception.getMessage().contains("not valid"),
                    "Exception message should indicate the password is invalid");
        }

        /**
         * Tests that creating a Password with an empty string throws an IllegalArgumentException.
         */
        @Test
        void shouldThrowExceptionWhenPasswordIsEmpty() {
            Exception exception = assertThrows(IllegalArgumentException.class, () -> new Password(""));
            assertTrue(exception.getMessage().contains("not valid"),
                    "Exception message should indicate the password is invalid");
        }

        /**
         * Tests that creating a Password that doesn’t meet complexity requirements throws an exception.
         * For example, no uppercase, no digits, or too short.
         */
        @Test
        void shouldThrowExceptionWhenPasswordDoesNotMeetRequirements() {
            assertAll(
                    () -> assertThrows(IllegalArgumentException.class, () -> new Password("abcdefg")),
                    () -> assertThrows(IllegalArgumentException.class, () -> new Password("ABCDEFG")),
                    () -> assertThrows(IllegalArgumentException.class, () -> new Password("1234567")),
                    () -> assertThrows(IllegalArgumentException.class, () -> new Password("Abcdefg"))
            );
        }

        /**
         * Tests that an existing Password object can be updated successfully when the new password is valid.
         */
        @Test
        void shouldUpdatePasswordSuccessfullyWhenValid() {
            Password password = new Password("OldPass1!");
            assertDoesNotThrow(() -> password.updatePassword("NewPass2@"),
                    "Updating to a valid password should not throw an exception");
        }

        /**
         * Tests that updating a password with an invalid value throws an exception.
         */
        @Test
        void shouldThrowExceptionWhenUpdatingWithInvalidPassword() {
            Password password = new Password("Valid123!");

            assertThrows(IllegalArgumentException.class,
                    () -> password.updatePassword("weak"),
                    "Updating with an invalid password should throw an exception");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {
        /**
         * Tests that the password field is correctly set when a valid password is provided.
         * (Accessed reflectively, since there is no getter.)
         */
        @Test
        void shouldStorePasswordValueInternally() throws Exception {
            Password password = new Password("Strong123!");
            var field = Password.class.getDeclaredField("password");
            field.setAccessible(true);
            String storedValue = (String) field.get(password);

            assertEquals("Strong123!", storedValue, "Password should be stored internally as provided");
        }

        /**
         * Tests that the regex used for validation enforces complexity correctly
         * by checking it through reflection.
         */
        @Test
        void shouldHaveCorrectValidationRegex() throws Exception {
            var field = Password.class.getDeclaredField("regexValid");
            field.setAccessible(true);
            String regex = (String) field.get(new Password("Valid123!"));

            assertTrue(regex.contains("(?=.*[A-Z])") &&
                            regex.contains("(?=.*[a-z])") &&
                            regex.contains("(?=.*[0-9\\W])"),
                    "Regex should enforce uppercase, lowercase, and number/special character rules");
        }

        /**
         * Tests that an exception message clearly describes password requirements.
         */
        @Test
        void shouldProvideDescriptiveExceptionMessage() {
            Exception exception = assertThrows(IllegalArgumentException.class,
                    () -> new Password("abc"));
            assertTrue(exception.getMessage().contains("8 characters"),
                    "Exception message should describe password requirements clearly");
        }
    }
}