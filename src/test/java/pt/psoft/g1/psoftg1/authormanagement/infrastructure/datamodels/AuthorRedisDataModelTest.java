package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Opaque-Box Tests
 * SUT: AuthorRedisDataModel
 * Testa o comportamento do data model Redis sem conhecer detalhes de implementação
 */
/*@DisplayName("AuthorRedisDataModel - Opaque-Box Tests")
class AuthorRedisDataModelTest {

    @Test
    @DisplayName("Should create Redis data model with all fields")
    void testCreateWithAllFields() {
        // Act
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, 
            "John Doe", 
            "Biography", 
            "photo.jpg", 
            1L
        );

        // Assert
        assertNotNull(dataModel);
        assertEquals(1L, dataModel.getAuthorNumber());
        assertEquals("John Doe", dataModel.getName());
        assertEquals("Biography", dataModel.getBio());
        assertEquals("photo.jpg", dataModel.getPhotoURI());
        assertEquals(1L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should create data model with null photo")
    void testCreateWithNullPhoto() {
        // Act
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, 
            "John Doe", 
            "Biography", 
            null, 
            1L
        );

        // Assert
        assertNotNull(dataModel);
        assertNull(dataModel.getPhotoURI());
    }

    @Test
    @DisplayName("Should allow updating name via setter")
    void testSetName() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "Original Name", "Bio", null, 1L
        );

        // Act
        dataModel.setName("Updated Name");

        // Assert
        assertEquals("Updated Name", dataModel.getName());
    }

    @Test
    @DisplayName("Should allow updating bio via setter")
    void testSetBio() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "Name", "Original Bio", null, 1L
        );

        // Act
        dataModel.setBio("Updated Bio");

        // Assert
        assertEquals("Updated Bio", dataModel.getBio());
    }

    @Test
    @DisplayName("Should allow updating photo URI")
    void testSetPhotoURI() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "Name", "Bio", "old.jpg", 1L
        );

        // Act
        dataModel.setPhotoURI("new.jpg");

        // Assert
        assertEquals("new.jpg", dataModel.getPhotoURI());
    }

    @Test
    @DisplayName("Should return correct name value")
    void testGetName() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "Test Name", "Bio", null, 1L
        );

        // Act & Assert
        assertEquals("Test Name", dataModel.getName());
        assertEquals("Test Name", dataModel.getNameValue());
    }

    @Test
    @DisplayName("Should return correct bio value")
    void testGetBio() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "Name", "Test Bio", null, 1L
        );

        // Act & Assert
        assertEquals("Test Bio", dataModel.getBio());
        assertEquals("Test Bio", dataModel.getBioValue());
    }

    @Test
    @DisplayName("Should handle author number as Redis key")
    void testAuthorNumberAsKey() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            123L, "Name", "Bio", null, 1L
        );

        // Act & Assert
        assertEquals(123L, dataModel.getAuthorNumber());
    }

    @Test
    @DisplayName("Should maintain version for optimistic locking")
    void testVersionManagement() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "Name", "Bio", null, 1L
        );

        // Act
        dataModel.setVersion(5L);

        // Assert
        assertEquals(5L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should allow setting null values")
    void testSetNullValues() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "Name", "Bio", "photo.jpg", 1L
        );

        // Act
        dataModel.setName(null);
        dataModel.setBio(null);
        dataModel.setPhotoURI(null);

        // Assert
        assertNull(dataModel.getName());
        assertNull(dataModel.getBio());
        assertNull(dataModel.getPhotoURI());
    }
}*/
