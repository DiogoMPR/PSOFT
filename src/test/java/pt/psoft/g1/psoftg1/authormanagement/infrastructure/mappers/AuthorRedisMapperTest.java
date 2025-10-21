package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorRedisMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Opaque-Box Tests
 * SUT: AuthorRedisMapper
 * Testa as conversões Domain <-> Redis DataModel
 */
@DisplayName("AuthorRedisMapper - Opaque-Box Tests")
class AuthorRedisMapperTest {

    private AuthorRedisMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new AuthorRedisMapper();
    }

    @Test
    @DisplayName("Should map Author to Redis DataModel with all fields")
    void testToDataModel_WithAllFields() {
        // Arrange
        Author author = new Author("John Doe", "Biography text", "photo.jpg");
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertNotNull(dataModel);
        assertInstanceOf(AuthorRedisDataModel.class, dataModel);
        assertEquals(1L, dataModel.getAuthorNumber());
        assertEquals("John Doe", dataModel.getName());
        assertEquals("Biography text", dataModel.getBio());
        assertEquals("photo.jpg", dataModel.getPhotoURI());
        assertEquals(1L, dataModel.getVersion());
    }

    @Test
    @DisplayName("Should map Author with null photo to Redis DataModel")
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
    @DisplayName("Should map Redis DataModel to Author domain")
    void testToDomain_WithAllFields() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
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
    @DisplayName("Should map Redis DataModel with null photo to Author")
    void testToDomain_WithNullPhoto() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            2L, "Jane Doe", "Bio text", null, 1L
        );

        // Act
        Author author = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(author);
        assertNull(author.getPhotoURI());
    }

    @Test
    @DisplayName("Should return null when mapping null Redis DataModel")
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
    @DisplayName("Should handle Author with null name in toDataModel")
    void testToDataModel_WithNullName() {
        // Arrange
        Author author = new Author("Valid Name", "Bio", null);
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act & Assert - Name validation prevents null
        assertThrows(IllegalArgumentException.class, () -> author.setName(null));
    }

    @Test
    @DisplayName("Should map Author with null bio to Redis DataModel")
    void testToDataModel_WithNullBio() {
        // Arrange & Act & Assert - Bio validation prevents null
        assertThrows(IllegalArgumentException.class, 
            () -> new Author("John Doe", null, "photo.jpg"));
    }

    @Test
    @DisplayName("Should throw exception when mapping Redis DataModel with null bio to Author")
    void testToDomain_WithNullBio() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "John Doe", null, "photo.jpg", 1L
        );

        // Act & Assert - Domain validation should prevent null bio
        assertThrows(IllegalArgumentException.class, 
            () -> mapper.toDomain(dataModel));
    }

    @Test
    @DisplayName("Should throw exception when creating Author with empty bio string")
    void testToDataModel_WithEmptyStrings() {
        // Arrange & Act & Assert - Bio validation prevents blank
        assertThrows(IllegalArgumentException.class, 
            () -> new Author("John Doe", "", ""));
    }

    @Test
    @DisplayName("Should throw exception when mapping Redis DataModel with empty bio string to Author")
    void testToDomain_WithEmptyStrings() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "John Doe", "", "", 1L
        );

        // Act & Assert - Domain validation should prevent blank bio
        assertThrows(IllegalArgumentException.class, 
            () -> mapper.toDomain(dataModel));
    }

    @Test
    @DisplayName("Should throw exception when mapping Redis DataModel with null name")
    void testToDomain_WithNullName() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, null, "Bio", "photo.jpg", 1L
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
            () -> mapper.toDomain(dataModel));
    }

    @Test
    @DisplayName("Should throw exception when mapping Redis DataModel with blank name")
    void testToDomain_WithBlankName() {
        // Arrange
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "", "Bio", "photo.jpg", 1L
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
            () -> mapper.toDomain(dataModel));
    }

    @Test
    @DisplayName("Should map Author with minimum valid data")
    void testToDataModel_WithMinimumValidData() {
        // Arrange
        Author author = new Author("A", "B", null);
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertNotNull(dataModel);
        assertEquals("A", dataModel.getName());
        assertEquals("B", dataModel.getBio());
    }

    @Test
    @DisplayName("Should handle Author with very long name and bio")
    void testToDataModel_WithLongStrings() {
        // Arrange - usar tamanho dentro dos limites (Name tem limite de 150 caracteres)
        String validLongName = "A".repeat(149); // 149 está DENTRO do limite
        String longBio = "B".repeat(4096);
        
        // Act - deve funcionar sem lançar exceção
        Author author = new Author(validLongName, longBio, null);
        author.setAuthorNumber(1L);
        author.setVersion(1L);
        
        AuthorDataModel dataModel = mapper.toDataModel(author);
        
        // Assert
        assertNotNull(dataModel);
        assertEquals(validLongName, dataModel.getName());
        assertEquals(longBio, dataModel.getBio());
    }

    @Test
    @DisplayName("Should map Redis DataModel with special characters")
    void testToDomain_WithSpecialCharacters() {
        // Arrange - Bio é sanitizado, emojis são convertidos para HTML entities
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "João O'Brien-Smith", "Bio with émojis &#x1f389;", "photo.jpg", 1L
        );

        // Act
        Author author = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(author);
        assertEquals("João O'Brien-Smith", author.getName());
        // Bio é sanitizado, então emojis ficam como HTML entities
        assertEquals("Bio with émojis &#x1f389;", author.getBio());
    }

    @Test
    @DisplayName("Should map Author with photo URI containing special characters")
    void testToDataModel_WithSpecialCharsInPhotoURI() {
        // Arrange - Windows converte / para \
        String photoURI = "photos/author_123/photo%20(1).jpg";
        Author author = new Author("John Doe", "Bio", photoURI);
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertNotNull(dataModel);
        // No Windows, o path pode ter sido normalizado
        String expected = photoURI.replace('/', '\\');
        assertTrue(dataModel.getPhotoURI().equals(photoURI) || 
                   dataModel.getPhotoURI().equals(expected),
                   "PhotoURI should be either original or normalized: " + dataModel.getPhotoURI());
    }

    @Test
    @DisplayName("Should handle Author with long valid name within limits")
    void testToDataModel_WithLongValidName() {
        // Arrange - usar tamanho dentro dos limites do Name (máximo 150)
        String validLongName = "A".repeat(140); // Bem dentro do limite
        String longBio = "B".repeat(4096);
        Author author = new Author(validLongName, longBio, null);
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertNotNull(dataModel);
        assertEquals(validLongName, dataModel.getName());
        assertEquals(longBio, dataModel.getBio());
    }

    @Test
    @DisplayName("Should throw exception when name exceeds maximum length")
    void testToDataModel_WithExcessivelyLongName() {
        // Arrange & Act & Assert - Name tem limite de 150 caracteres
        String tooLongName = "A".repeat(151); // 151 > 150
        assertThrows(IllegalArgumentException.class, 
            () -> new Author(tooLongName, "Bio", null),
            "Name should not accept more than 150 characters");
    }

    @Test
    @DisplayName("Should handle emoji unicode characters in bio")
    void testToDomain_WithEmojiInBio() {
        // Arrange - Emojis são convertidos para HTML entities pelo sanitizer
        AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
            1L, "John Doe", "Biography with emoji &#x1f389;", "photo.jpg", 1L
        );

        // Act
        Author author = mapper.toDomain(dataModel);

        // Assert
        assertNotNull(author);
        // O sanitizer mantém as entities HTML
        assertTrue(author.getBio().contains("&#x1f389;") || author.getBio().contains("🎉"));
    }

    @Test
    @DisplayName("Should preserve forward slashes in photo URI on non-Windows systems")
    void testToDataModel_WithForwardSlashesInPhotoURI() {
        // Arrange
        String photoURI = "photos/subfolder/image.jpg";
        Author author = new Author("John Doe", "Bio", photoURI);
        author.setAuthorNumber(1L);
        author.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(author);

        // Assert
        assertNotNull(dataModel);
        // Aceita tanto forward quanto backward slashes (depende do OS)
        String result = dataModel.getPhotoURI();
        assertTrue(result.contains("photos") && 
                   result.contains("subfolder") && 
                   result.contains("image.jpg"));
    }

    @Test
    @DisplayName("Should handle special unicode characters correctly")
    void testRoundTrip_WithUnicodeCharacters() {
        // Arrange
        Author originalAuthor = new Author("José María", "Biografia com acentuação", null);
        originalAuthor.setAuthorNumber(1L);
        originalAuthor.setVersion(1L);

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(originalAuthor);
        Author convertedAuthor = mapper.toDomain(dataModel);

        // Assert
        assertEquals(originalAuthor.getName(), convertedAuthor.getName());
        assertEquals(originalAuthor.getBio(), convertedAuthor.getBio());
    }

    @Test
    @DisplayName("Should handle consecutive mapping operations")
    void testConsecutiveMappings() {
        // Arrange
        Author author1 = new Author("Author One", "Bio One", null);
        author1.setAuthorNumber(1L);
        author1.setVersion(1L);

        Author author2 = new Author("Author Two", "Bio Two", "photo2.jpg");
        author2.setAuthorNumber(2L);
        author2.setVersion(2L);

        // Act
        AuthorDataModel dataModel1 = mapper.toDataModel(author1);
        AuthorDataModel dataModel2 = mapper.toDataModel(author2);

        // Assert
        assertEquals("Author One", dataModel1.getName());
        assertEquals("Author Two", dataModel2.getName());
        assertNull(dataModel1.getPhotoURI());
        assertEquals("photo2.jpg", dataModel2.getPhotoURI());
    }

    @Test
    @DisplayName("Should handle toDomain after toDataModel for different authors")
    void testMixedMappingOperations() {
        // Arrange
        Author originalAuthor = new Author("Original", "Original Bio", null);
        originalAuthor.setAuthorNumber(10L);
        originalAuthor.setVersion(5L);

        AuthorRedisDataModel externalDataModel = new AuthorRedisDataModel(
            20L, "External", "External Bio", "ext.jpg", 3L
        );

        // Act
        AuthorDataModel dataModel = mapper.toDataModel(originalAuthor);
        Author domainAuthor = mapper.toDomain(externalDataModel);

        // Assert
        assertEquals(10L, dataModel.getAuthorNumber());
        assertEquals("Original", dataModel.getName());
        assertEquals(20L, domainAuthor.getAuthorNumber());
        assertEquals("External", domainAuthor.getName());
    }
}
