package pt.psoft.g1.psoftg1.readermanagement.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link EmailAddress} class.
 *
 * <p>
 * This test suite includes both opaque-box (black-box) tests that validate
 * the external behavior of the class and transparent-box (white-box) tests
 * that inspect or manipulate its internal state.
 * </p>
 */
class EmailAddressTest {

    private Validator validator;

    /**
     * Initializes the Jakarta Bean Validator before each test.
     */
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that a valid email address passes validation.
         */
        @Test
        void shouldAcceptValidEmailAddress() {
            EmailAddress emailAddress = new EmailAddress("john.doe@example.com");

            Set<ConstraintViolation<EmailAddress>> violations = validator.validate(emailAddress);

            assertTrue(violations.isEmpty(), "Expected no validation errors for a valid email address.");
        }

        /**
         * Verifies that an invalid email address fails validation.
         */
        @Test
        void shouldRejectInvalidEmailAddress() {
            EmailAddress emailAddress = new EmailAddress("invalid-email");

            Set<ConstraintViolation<EmailAddress>> violations = validator.validate(emailAddress);

            assertFalse(violations.isEmpty(), "Expected validation errors for an invalid email address.");
        }

        /**
         * Verifies that a null email address fails validation.
         */
        @Test
        void shouldAllowNullEmailAddress() {
            EmailAddress emailAddress = new EmailAddress(null);

            Set<ConstraintViolation<EmailAddress>> violations = validator.validate(emailAddress);

            assertTrue(violations.isEmpty(), "Expected no validation errors for a null email address.");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {
        /**
         * Ensures that the internal field is properly set after instantiation.
         */
        @Test
        void shouldStoreEmailAddressInternally() {
            String input = "user@domain.com";
            EmailAddress emailAddress = new EmailAddress(input);

            String storedAddress = (String) getInternalField(emailAddress, "address");

            assertEquals(input, storedAddress, "Internal 'address' field should match the provided input.");
        }

        /**
         * Ensures that the protected no-args constructor can be invoked.
         */
        @Test
        void shouldCreateInstanceUsingProtectedConstructor() {
            EmailAddress emailAddress = new EmailAddress();

            assertNotNull(emailAddress, "Instance created with protected constructor should not be null.");
        }

        /**
         * Utility method to access a private or protected field using reflection.
         */
        private Object getInternalField(Object target, String fieldName) {
            try {
                var field = target.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (ReflectiveOperationException e) {
                fail("Failed to access internal field: " + fieldName);
                return null;
            }
        }
    }
}