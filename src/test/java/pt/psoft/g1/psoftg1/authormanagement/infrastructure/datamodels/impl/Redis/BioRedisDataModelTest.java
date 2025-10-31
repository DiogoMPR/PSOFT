package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BioRedisDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndToString() {
            // Arrange
            String bioText = "This is a valid biography.";

            // Act
            BioRedisDataModel bioModel = new BioRedisDataModel(bioText);

            // Assert
            assertEquals(bioText, bioModel.toString());
        }

        @Test
        void testSetBioWithValidValue() {
            // Arrange
            BioRedisDataModel bioModel = new BioRedisDataModel("Initial bio");
            String newBio = "Updated biography text.";

            // Act
            bioModel.setBio(newBio);

            // Assert
            assertEquals(newBio, bioModel.toString());
        }

        @Test
        void testSetBioThrowsExceptionWhenNull() {
            // Arrange
            BioRedisDataModel bioModel = new BioRedisDataModel("Valid bio");

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> bioModel.setBio(null));
            assertEquals("Bio cannot be null", exception.getMessage());
        }

        @Test
        void testSetBioThrowsExceptionWhenBlank() {
            // Arrange
            BioRedisDataModel bioModel = new BioRedisDataModel("Valid bio");

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> bioModel.setBio("  "));
            assertEquals("Bio cannot be blank", exception.getMessage());
        }

        @Test
        void testSetBioThrowsExceptionWhenTooLong() {
            // Arrange
            String longBio = "a".repeat(4097);
            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new BioRedisDataModel(longBio));
            assertEquals("Bio has a maximum of 4096 characters", exception.getMessage());
        }

        @Test
        void testProtectedDefaultConstructor() {
            // Arrange & Act
            BioRedisDataModel bioModel = new BioRedisDataModel();

            // Assert
            assertNull(bioModel.getBio());
        }

        @Test
        void testSetBioSanitizesHtml() {
            // Arrange
            String unsafeBio = "<script>alert('XSS');</script>Safe content";
            BioRedisDataModel bioModel = new BioRedisDataModel("Initial bio");

            // Act
            bioModel.setBio(unsafeBio);

            // Assert
            assertFalse(bioModel.getBio().contains("<script>"));
            assertTrue(bioModel.getBio().contains("Safe content"));
        }
    }
}