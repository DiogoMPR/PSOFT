package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

import static org.junit.jupiter.api.Assertions.*;

class BioMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {


        @Test
        void testConstructorSetsBioCorrectly() {
            String unsanitized = "<b>Hello World!</b>";
            String sanitized = StringUtilsCustom.sanitizeHtml(unsanitized);

            BioMongoDataModel bioModel = new BioMongoDataModel(unsanitized);

            assertNotNull(bioModel);
            assertEquals(sanitized, bioModel.getBio());
            assertEquals(sanitized, bioModel.toString());
        }

        @Test
        void testProtectedDefaultConstructor() throws Exception {
            var constructor = BioMongoDataModel.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            BioMongoDataModel bioModel = constructor.newInstance();

            assertNotNull(bioModel);
            assertNull(bioModel.getBio());
        }

        @Test
        void testSetBioUpdatesValue() {
            BioMongoDataModel bioModel = new BioMongoDataModel("Initial bio");
            String updated = "<p>Updated bio!</p>";
            String sanitized = StringUtilsCustom.sanitizeHtml(updated);

            bioModel.setBio(updated);

            assertEquals(sanitized, bioModel.getBio());
        }

        @Test
        void testSetBioThrowsWhenNull() {
            BioMongoDataModel bioModel = new BioMongoDataModel("Valid bio");

            Exception ex = assertThrows(IllegalArgumentException.class, () -> bioModel.setBio(null));
            assertEquals("Bio cannot be null", ex.getMessage());
        }

        @Test
        void testSetBioThrowsWhenBlank() {
            BioMongoDataModel bioModel = new BioMongoDataModel("Non-empty");

            Exception ex = assertThrows(IllegalArgumentException.class, () -> bioModel.setBio("   "));
            assertEquals("Bio cannot be blank", ex.getMessage());
        }

        @Test
        void testSetBioThrowsWhenTooLong() {
            BioMongoDataModel bioModel = new BioMongoDataModel("Short bio");
            String tooLong = "a".repeat(4097);

            Exception ex = assertThrows(IllegalArgumentException.class, () -> bioModel.setBio(tooLong));
            assertEquals("Bio has a maximum of 4096 characters", ex.getMessage());
        }

        @Test
        void testToStringAndGetBioConsistency() {
            String input = "<script>alert('hi')</script>";
            String expected = StringUtilsCustom.sanitizeHtml(input);

            BioMongoDataModel bioModel = new BioMongoDataModel(input);

            assertEquals(expected, bioModel.getBio());
            assertEquals(expected, bioModel.toString());
        }

        @Test
        void testMultipleSetBioCalls() {
            BioMongoDataModel bioModel = new BioMongoDataModel("First");
            bioModel.setBio("Second");
            bioModel.setBio("Third");

            assertEquals("Third", bioModel.getBio());
        }
    }
}