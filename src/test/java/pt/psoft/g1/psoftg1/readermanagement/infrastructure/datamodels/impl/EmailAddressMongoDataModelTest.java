package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.EmailAddressMongoDataModel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;


/**
 * Unit tests for {@link pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.EmailAddressMongoDataModel}.
 *
 * <p>These are opaque-box tests that verify the public behavior of the class
 * without inspecting internal implementation details.</p>
 */
class EmailAddressMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that an EmailAddressMongoDataModel instance is correctly initialized
         * with an email address provided via the constructor.
         */

        @Test
        void shouldInitializeEmailWithConstructor() {
            EmailAddressMongoDataModel model = new EmailAddressMongoDataModel("john.doe@example.com");

            assertEquals("john.doe@example.com", model.getAddress(),
                    "Email address should match the constructor parameter");
        }

        /**
         * Verifies that the default constructor initializes the email address to null.
         */
        @Test
        void shouldInitializeEmailToNullWithDefaultConstructor() {
            EmailAddressMongoDataModel model = new EmailAddressMongoDataModel();

            assertNull(model.getAddress(), "Email address should be null by default");
        }

        /**
         * Verifies that the email address field can be updated using the setter method.
         */
        @Test
        void shouldAllowSettingEmailAddress() {
            EmailAddressMongoDataModel model = new EmailAddressMongoDataModel();
            model.setAddress("jane.doe@example.org");

            assertEquals("jane.doe@example.org", model.getAddress(),
                    "Email address should update after using setter");
        }

        /**
         * Verifies that the email address field can be set to null.
         */
        @Test
        void shouldAllowSettingEmailToNull() {
            EmailAddressMongoDataModel model = new EmailAddressMongoDataModel("temp@example.com");
            model.setAddress(null);

            assertNull(model.getAddress(), "Email address should be null after setting to null");
        }

        /**
         * Verifies that modifying a local variable referencing the email string
         * does not affect the internal state of the object.
         */
        @Test
        void shouldMaintainImmutabilityForEmailReference() {
            EmailAddressMongoDataModel model = new EmailAddressMongoDataModel("secure@example.com");
            String localRef = model.getAddress();
            localRef = "hacked@example.com";

            assertEquals("secure@example.com", model.getAddress(),
                    "Changing local variable should not affect internal email value");
        }

        /**
         * Verifies that the model can handle email addresses with special characters and subdomains.
         */
        @Test
        void shouldSupportComplexEmailFormats() {
            String complexEmail = "user.name+alias@sub.domain-example.co.uk";
            EmailAddressMongoDataModel model = new EmailAddressMongoDataModel(complexEmail);

            assertEquals(complexEmail, model.getAddress(),
                    "Email model should store complex email addresses correctly");
        }
    }
}