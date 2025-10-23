package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Opaque-Box Tests
 * SUT: AuthorSQLDataModel
 * Testa o comportamento do data model SQL sem conhecer detalhes de implementação
 */
/*@DisplayName("AuthorSQLDataModel - Opaque-Box Tests")
class AuthorSQLDataModelTest {

    @Test
    @DisplayName("Should create data model with all fields")
    void testCreateWithAllFields() {
        // Act
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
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
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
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
    @DisplayName("Should allow updating name")
    void testSetName() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "Original Name", "Bio", null, 1L
        );

        // Act
        dataModel.setName("Updated Name");

        // Assert
        assertEquals("Updated Name", dataModel.getName());
    }

    @Test
    @DisplayName("Should allow updating bio")
    void testSetBio() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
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
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "Name", "Bio", "old.jpg", 1L
        );

        // Act
        dataModel.setPhotoURI("new.jpg");

        // Assert
        assertEquals("new.jpg", dataModel.getPhotoURI());
    }

    @Test
    @DisplayName("Should allow setting null photo URI")
    void testSetNullPhotoURI() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "Name", "Bio", "photo.jpg", 1L
        );

        // Act
        dataModel.setPhotoURI(null);

        // Assert
        assertNull(dataModel.getPhotoURI());
    }

    @Test
    @DisplayName("Should allow updating author number")
    void testSetAuthorNumber() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "Name", "Bio", null, 1L
        );

        // Act
        dataModel.setAuthorNumber(999L);

        // Assert
        assertEquals(999L, dataModel.getAuthorNumber());
    }

    @Test
    @DisplayName("Should allow updating version")
    void testSetVersion() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "Name", "Bio", null, 1L
        );

        // Act
        dataModel.setVersion(5L);

        // Assert
        assertEquals(5L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should handle long bio text")
    void testLongBio() {
        // Arrange
        String longBio = "a".repeat(4096);

        // Act
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "Name", longBio, null, 1L
        );

        // Assert
        assertEquals(4096, dataModel.getBio().length());
    }

    @Test
    @DisplayName("Should maintain data integrity after multiple updates")
    void testMultipleUpdates() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "Name", "Bio", null, 1L
        );

        // Act
        dataModel.setName("First Update");
        dataModel.setBio("Bio Update");
        dataModel.setPhotoURI("photo.jpg");
        dataModel.setVersion(2L);

        // Assert
        assertEquals("First Update", dataModel.getName());
        assertEquals("Bio Update", dataModel.getBio());
        assertEquals("photo.jpg", dataModel.getPhotoURI());
        assertEquals(2L, dataModel.getVersion());
    }
}*/
