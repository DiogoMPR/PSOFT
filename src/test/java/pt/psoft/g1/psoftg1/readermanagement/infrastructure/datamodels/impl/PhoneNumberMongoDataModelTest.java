package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.PhoneNumberMongoDataModel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for {@link pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.PhoneNumberMongoDataModel}.
 *
 * <p>These are opaque-box tests that verify the public behavior of the class
 * without inspecting internal implementation details.</p>
 */
class PhoneNumberMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that a PhoneNumberMongoDataModel instance is correctly initialized
         * with a phone number provided via the constructor.
         */
        @Test
        void shouldInitializePhoneNumberWithConstructor() {
            PhoneNumberMongoDataModel model = new PhoneNumberMongoDataModel("912345678");

            assertEquals("912345678", model.getPhoneNumber(),
                    "Phone number should match the constructor parameter");
        }

        /**
         * Verifies that the default constructor initializes the phone number to null.
         */
        @Test
        void shouldInitializePhoneNumberToNullWithDefaultConstructor() {
            PhoneNumberMongoDataModel model = new PhoneNumberMongoDataModel();

            assertNull(model.getPhoneNumber(), "Phone number should be null by default");
        }

        /**
         * Verifies that the phone number field can be updated using the setter method.
         */
        @Test
        void shouldAllowSettingPhoneNumber() {
            PhoneNumberMongoDataModel model = new PhoneNumberMongoDataModel();
            model.setPhoneNumber("987654321");

            assertEquals("987654321", model.getPhoneNumber(),
                    "Phone number should update after using setter");
        }

        /**
         * Verifies that the phone number can be set to null.
         */
        @Test
        void shouldAllowSettingPhoneNumberToNull() {
            PhoneNumberMongoDataModel model = new PhoneNumberMongoDataModel("999888777");
            model.setPhoneNumber(null);

            assertNull(model.getPhoneNumber(), "Phone number should be null after setting to null");
        }

        /**
         * Verifies that modifying a local variable referencing the phone number string
         * does not affect the internal state of the object.
         */
        @Test
        void shouldMaintainImmutabilityForPhoneReference() {
            PhoneNumberMongoDataModel model = new PhoneNumberMongoDataModel("123456789");
            String phoneRef = model.getPhoneNumber();
            phoneRef = "000000000";

            assertEquals("123456789", model.getPhoneNumber(),
                    "Changing local variable should not affect internal phone number value");
        }

        /**
         * Verifies that the model can handle formatted phone numbers (e.g., with spaces or plus signs).
         */
        @Test
        void shouldSupportFormattedPhoneNumbers() {
            String formattedPhone = "+351 912 345 678";
            PhoneNumberMongoDataModel model = new PhoneNumberMongoDataModel(formattedPhone);

            assertEquals(formattedPhone, model.getPhoneNumber(),
                    "Model should store formatted phone numbers correctly");
        }

        /**
         * Verifies that the model correctly accepts very long but valid phone number strings.
         */
        @Test
        void shouldAcceptLongPhoneNumbers() {
            String longNumber = "1".repeat(30);
            PhoneNumberMongoDataModel model = new PhoneNumberMongoDataModel(longNumber);

            assertEquals(longNumber, model.getPhoneNumber(),
                    "Model should accept very long phone number strings");
        }
    }
}