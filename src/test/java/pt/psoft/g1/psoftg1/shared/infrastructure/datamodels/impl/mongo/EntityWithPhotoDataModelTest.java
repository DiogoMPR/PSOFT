package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityWithPhotoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_WithPhoto_ShouldSetPhoto() {
            // Arrange
            PhotoDataModel photo = new PhotoDataModel("photo123.jpg");

            // Act
            EntityWithPhotoDataModel entity = new EntityWithPhotoDataModel(photo);

            // Assert
            assertEquals(photo, entity.getPhoto(), "Constructor should set the photo correctly.");
        }

        @Test
        void defaultConstructor_ShouldInitializeWithNullPhoto() {
            // Arrange & Act
            EntityWithPhotoDataModel entity = new EntityWithPhotoDataModel();

            // Assert
            assertNull(entity.getPhoto(), "Default constructor should initialize photo as null.");
        }

        @Test
        void setPhoto_ShouldAssignPhoto() {
            // Arrange
            EntityWithPhotoDataModel entity = new EntityWithPhotoDataModel();
            PhotoDataModel newPhoto = new PhotoDataModel("image001.png");

            // Act
            entity.setPhoto(newPhoto);

            // Assert
            assertEquals(newPhoto, entity.getPhoto(), "setPhoto() should assign the given photo.");
        }

        @Test
        void setPhoto_ShouldAllowNullPhoto() {
            // Arrange
            EntityWithPhotoDataModel entity = new EntityWithPhotoDataModel();
            entity.setPhoto(new PhotoDataModel("temp.png"));

            // Act
            entity.setPhoto(null);

            // Assert
            assertNull(entity.getPhoto(), "setPhoto() should allow setting photo to null.");
        }

        @Test
        void setPhotoInternal_WithPhotoURI_ShouldCreatePhotoDataModel() {
            // Arrange
            EntityWithPhotoDataModel entity = new EntityWithPhotoDataModel();
            String uri = "photoURI_001";

            // Act
            entity.setPhotoInternal(uri);

            // Assert
            assertNotNull(entity.getPhoto(), "setPhotoInternal(String) should create a new PhotoDataModel.");
            assertEquals(uri, entity.getPhoto().getPhotoFile(), "Created PhotoDataModel should have the provided URI.");
        }

        @Test
        void setPhotoInternal_WithPhotoModel_ShouldReplaceExistingPhoto() {
            // Arrange
            EntityWithPhotoDataModel entity = new EntityWithPhotoDataModel(new PhotoDataModel("old_photo.png"));
            PhotoDataModel newPhoto = new PhotoDataModel("new_photo.png");

            // Act
            entity.setPhotoInternal(newPhoto);

            // Assert
            assertEquals(newPhoto, entity.getPhoto(), "setPhotoInternal(PhotoDataModel) should replace the existing photo.");
        }

        @Test
        void getPhoto_ShouldReturnSameInstance() {
            // Arrange
            PhotoDataModel photo = new PhotoDataModel("photo.png");
            EntityWithPhotoDataModel entity = new EntityWithPhotoDataModel(photo);

            // Act
            PhotoDataModel result = entity.getPhoto();

            // Assert
            assertSame(photo, result, "getPhoto() should return the same instance set in constructor.");
        }
    }
}