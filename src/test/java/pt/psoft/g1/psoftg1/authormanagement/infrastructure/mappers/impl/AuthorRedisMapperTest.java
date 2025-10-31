package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import static org.junit.jupiter.api.Assertions.*;

class AuthorRedisMapperTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        private final AuthorRedisMapper mapper = new AuthorRedisMapper();

        @Test
        void testToDataModel_WithValidAuthor_ReturnsCorrectDataModel() {
            // Arrange
            Author author = new Author("John Doe", "Experienced writer", "photo.jpg");
            author.setAuthorNumber("A001");
            author.setVersion(5L);

            // Act
            AuthorRedisDataModel dataModel = mapper.toDataModel(author);

            // Assert
            assertNotNull(dataModel);
            assertEquals("A001", dataModel.getAuthorNumber());
            assertEquals("John Doe", dataModel.getNameValue());
            assertEquals("Experienced writer", dataModel.getBioValue());
            assertEquals("photo.jpg", dataModel.getPhotoURI());
            assertEquals(5L, dataModel.getVersion());
        }

        @Test
        void testToDataModel_WithNullAuthor_ReturnsNull() {
            // Arrange
            Author author = null;

            // Act
            AuthorRedisDataModel dataModel = mapper.toDataModel(author);

            // Assert
            assertNull(dataModel);
        }

        @Test
        void testToDomain_WithValidDataModel_ReturnsCorrectDomainAuthor() {
            // Arrange
            AuthorRedisDataModel dataModel = new AuthorRedisDataModel(
                    "A001",
                    "Jane Smith",
                    "Award-winning author",
                    "image.png",
                    3L
            );

            // Act
            Author author = mapper.toDomain(dataModel);

            // Assert
            assertNotNull(author);
            assertEquals("A001", author.getAuthorNumber());
            assertEquals("Jane Smith", author.getName());
            assertEquals("Award-winning author", author.getBio());
            assertEquals("image.png", author.getPhotoURI());
            assertEquals(3L, author.getVersion());
        }

        @Test
        void testToDomain_WithNullDataModel_ReturnsNull() {
            // Arrange
            AuthorRedisDataModel dataModel = null;

            // Act
            Author author = mapper.toDomain(dataModel);

            // Assert
            assertNull(author);
        }

        @Test
        void testToDomain_AndBackToDataModel_PreservesFields() {
            // Arrange
            Author originalAuthor = new Author("Mark Twain", "Famous novelist", "mark.png");
            originalAuthor.setAuthorNumber("AUTH123");
            originalAuthor.setVersion(10L);

            // Act
            AuthorRedisDataModel dataModel = mapper.toDataModel(originalAuthor);
            Author resultAuthor = mapper.toDomain(dataModel);

            // Assert
            assertEquals(originalAuthor.getAuthorNumber(), resultAuthor.getAuthorNumber());
            assertEquals(originalAuthor.getName(), resultAuthor.getName());
            assertEquals(originalAuthor.getBio(), resultAuthor.getBio());
            assertEquals(originalAuthor.getPhotoURI(), resultAuthor.getPhotoURI());
            assertEquals(originalAuthor.getVersion(), resultAuthor.getVersion());
        }
    }
}