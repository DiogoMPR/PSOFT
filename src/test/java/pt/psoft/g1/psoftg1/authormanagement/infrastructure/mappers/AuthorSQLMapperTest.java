package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorSQLMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Opaque-Box Tests
 * SUT: AuthorSQLMapper
 * Testa as conversões Domain <-> DataModel sem conhecer implementação interna
 */
@DisplayName("AuthorSQLMapper - Opaque-Box Tests")
class AuthorSQLMapperTest {

    private AuthorSQLMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new AuthorSQLMapper();
    }

    @Test
    @DisplayName("Should map Author to SQL DataModel with all fields")
    void testToDataModel_WithAllFields() {
        // Arrange
        Author author = new Author("John Doe", "Biography text", "photo.jpg");
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertNotNull(dataModel);
        assertEquals(1L, dataModel.getAuthorNumber());
        assertEquals("John Doe", dataModel.getName());
        assertEquals("Biography text", dataModel.getBio());
        assertEquals("photo.jpg", dataModel.getPhotoURI());
        assertEquals(1L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should map Author with null photo to DataModel")
    void testToDataModel_WithNullPhoto() {
        // Arrange
        Author author = new Author("Jane Doe", "Bio", null);
        author.setAuthorNumber(2L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertNotNull(dataModel);
        assertNull(dataModel.getPhotoURI());
    }

    @Test
    @DisplayName("Should return null when mapping null Author")
    void testToDataModel_WithNullAuthor() {
        // Act
        AuthorDataModel dataModel = mapper.toDataModel(null);

        // Assert
        assertNull(dataModel);
    }

    @Test
    @DisplayName("Should map SQL DataModel to Author domain")
    void testToDomain_WithAllFields() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            1L, "John Doe", "Biography", "photo.jpg", 1L
        );

        // Act
        Author author = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(author);
        assertEquals(1L, author.getAuthorNumber());
        assertEquals("John Doe", author.getName());
        assertEquals("Biography", author.getBio());
        assertEquals("photo.jpg", author.getPhotoURI());
        assertEquals(1L, author.getVersion());
    }

    @Test
    @DisplayName("Should map DataModel with null photo to Author")
    void testToDomain_WithNullPhoto() {
        // Arrange
        AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
            2L, "Jane Doe", "Bio text", null, 1L
        );

        // Act
        Author author = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(author);
        assertNull(author.getPhotoURI());
    }

    @Test
    @DisplayName("Should return null when mapping null DataModel")
    void testToDomain_WithNullDataModel() {
        // Act
        Author author = mapper.toDomain(null);

        // Assert
        assertNull(author);
    }

    @Test
    @DisplayName("Should preserve all data in round-trip conversion")
    void testRoundTripConversion() {
        // Arrange
        Author originalAuthor = new Author("Test Author", "Test Bio", "test.jpg");
        originalAuthor.setAuthorNumber(100L);
        originalAuthor.setVersion(3L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(originalAuthor);
        Author convertedAuthor = mapper.toDomain(dataModel);

        // Assert
        assertEquals(originalAuthor.getAuthorNumber(), convertedAuthor.getAuthorNumber());
        assertEquals(originalAuthor.getName(), convertedAuthor.getName());
        assertEquals(originalAuthor.getBio(), convertedAuthor.getBio());
        assertEquals(originalAuthor.getPhotoURI(), convertedAuthor.getPhotoURI());
        assertEquals(originalAuthor.getVersion(), convertedAuthor.getVersion());
    }

    @Test
    @DisplayName("Should handle Author with zero version")
    void testToDataModel_WithZeroVersion() {
        // Arrange
        Author author = new Author("Name", "Bio", null);
        author.setAuthorNumber(1L);
        author.setVersion(0L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertEquals(0L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should handle long bio in conversion")
    void testToDataModel_WithLongBio() {
        // Arrange
        String longBio = "a".repeat(4000);
        Author author = new Author("Name", longBio, null);
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertEquals(4000, dataModel.getBio().length());
    }
}
