package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BioSQLDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndToString() {
            // Arrange
            String bioText = "This is a valid biography.";

            // Act
            BioSQLDataModel bioModel = new BioSQLDataModel(bioText);

            // Assert
            assertEquals(bioText, bioModel.toString());
        }

        @Test
        void testSetBioWithValidValue() {
            // Arrange
            BioSQLDataModel bioModel = new BioSQLDataModel("Initial bio");
            String newBio = "Updated biography text.";

            // Act
            bioModel.setBio(newBio);

            // Assert
            assertEquals(newBio, bioModel.toString());
        }

        @Test
        void testSetBioThrowsExceptionWhenNull() {
            // Arrange
            BioSQLDataModel bioModel = new BioSQLDataModel("Valid bio");

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> bioModel.setBio(null));
            assertEquals("Bio cannot be null", exception.getMessage());
        }

        @Test
        void testSetBioThrowsExceptionWhenBlank() {
            // Arrange
            BioSQLDataModel bioModel = new BioSQLDataModel("Valid bio");

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> bioModel.setBio("  "));
            assertEquals("Bio cannot be blank", exception.getMessage());
        }

        @Test
        void testSetBioThrowsExceptionWhenTooLong() {
            // Arrange
            String longBio = "a".repeat(4097); // 1 character above the limit

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new BioSQLDataModel(longBio));
            assertEquals("Bio has a maximum of 4096 characters", exception.getMessage());
        }

        @Test
        void testSetBioSanitizesHtml() {
            // Arrange
            String unsafeBio = "<script>alert('XSS');</script>Safe content";
            BioSQLDataModel bioModel = new BioSQLDataModel("Initial bio");

            // Act
            bioModel.setBio(unsafeBio);

            // Assert
            assertFalse(bioModel.toString().contains("<script>"));
            assertTrue(bioModel.toString().contains("Safe content"));
        }
    }
}