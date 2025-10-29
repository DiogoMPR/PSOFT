package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhotoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_WithValidPhotoFile_ShouldSetPhotoFile() {
            // Arrange
            String expectedPhotoFile = "images/photo1.png";

            // Act
            PhotoDataModel photo = new PhotoDataModel(expectedPhotoFile);

            // Assert
            assertEquals(expectedPhotoFile, photo.getPhotoFile(),
                    "Constructor should correctly assign the provided photo file path.");
        }

        @Test
        void defaultConstructor_ShouldInitializePhotoFileAsNull() {
            // Arrange & Act
            PhotoDataModel photo = new PhotoDataModel();

            // Assert
            assertNull(photo.getPhotoFile(),
                    "Default constructor should initialize photoFile as null.");
        }

        @Test
        void setPhotoFile_ShouldUpdatePhotoFile() {
            // Arrange
            PhotoDataModel photo = new PhotoDataModel();
            String newPhotoFile = "/uploads/new_photo.jpg";

            // Act
            photo.setPhotoFile(newPhotoFile);

            // Assert
            assertEquals(newPhotoFile, photo.getPhotoFile(),
                    "setPhotoFile() should update the photoFile field.");
        }

        @Test
        void getPhotoFile_ShouldReturnCurrentValue() {
            // Arrange
            PhotoDataModel photo = new PhotoDataModel("path/to/photo.jpg");

            // Act
            String result = photo.getPhotoFile();

            // Assert
            assertEquals("path/to/photo.jpg", result,
                    "getPhotoFile() should return the correct path or URI.");
        }

        @Test
        void getId_ShouldReturnNullByDefault() {
            // Arrange
            PhotoDataModel photo = new PhotoDataModel("photo.png");

            // Act
            String id = photo.getId();

            // Assert
            assertNull(id,
                    "ID should be null by default before persistence.");
        }

        @Test
        void setPhotoFile_ShouldAcceptEmptyString() {
            // Arrange
            PhotoDataModel photo = new PhotoDataModel();

            // Act
            photo.setPhotoFile("");

            // Assert
            assertEquals("", photo.getPhotoFile(),
                    "setPhotoFile() should accept an empty string.");
        }

        @Test
        void multipleInstances_ShouldHaveIndependentState() {
            // Arrange
            PhotoDataModel photo1 = new PhotoDataModel("photo1.jpg");
            PhotoDataModel photo2 = new PhotoDataModel("photo2.jpg");

            // Act
            photo1.setPhotoFile("changed.jpg");

            // Assert
            assertNotEquals(photo1.getPhotoFile(), photo2.getPhotoFile(),
                    "Each PhotoDataModel instance should maintain independent state.");
        }
    }
}