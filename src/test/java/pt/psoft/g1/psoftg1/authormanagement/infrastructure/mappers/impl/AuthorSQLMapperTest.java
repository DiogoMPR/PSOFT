package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import static org.junit.jupiter.api.Assertions.*;

class AuthorSQLMapperTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        private final AuthorSQLMapper mapper = new AuthorSQLMapper();

        @Test
        void testToDataModel_WithValidAuthor_ReturnsCorrectDataModel() {
            // Arrange
            Author author = new Author("John Doe", "Skilled writer", "photo.png");
            author.setAuthorNumber("AUTH001");
            author.setVersion(2L);

            // Act
            AuthorSQLDataModel dataModel = mapper.toDataModel(author);

            // Assert
            assertNotNull(dataModel);
            assertEquals("AUTH001", dataModel.getAuthorNumber());
            assertEquals("John Doe", dataModel.getName());
            assertEquals("Skilled writer", dataModel.getBio());
            assertEquals("photo.png", dataModel.getPhotoURI());
            assertEquals(2L, dataModel.getVersion());
        }

        @Test
        void testToDataModel_WithNullAuthor_ReturnsNull() {
            // Arrange
            Author author = null;

            // Act
            AuthorSQLDataModel dataModel = mapper.toDataModel(author);

            // Assert
            assertNull(dataModel);
        }

        @Test
        void testToDomain_WithValidDataModel_ReturnsCorrectDomainObject() {
            // Arrange
            AuthorSQLDataModel dataModel = new AuthorSQLDataModel(
                    "AUTH002",
                    "Jane Smith",
                    "Expert in historical fiction",
                    "portrait.jpg",
                    5L
            );

            // Act
            Author author = mapper.toDomain(dataModel);

            // Assert
            assertNotNull(author);
            assertEquals("AUTH002", author.getAuthorNumber());
            assertEquals("Jane Smith", author.getName());
            assertEquals("Expert in historical fiction", author.getBio());
            assertEquals("portrait.jpg", author.getPhotoURI());
            assertEquals(5L, author.getVersion());
        }

        @Test
        void testToDomain_WithNullDataModel_ReturnsNull() {
            // Arrange
            AuthorSQLDataModel dataModel = null;

            // Act
            Author author = mapper.toDomain(dataModel);

            // Assert
            assertNull(author);
        }

        @Test
        void testToDomain_AndBackToDataModel_PreservesAllValues() {
            // Arrange
            Author originalAuthor = new Author("Emily Brontë", "Known for Wuthering Heights", "emily.jpg");
            originalAuthor.setAuthorNumber("AUTH123");
            originalAuthor.setVersion(7L);

            // Act
            AuthorSQLDataModel dataModel = mapper.toDataModel(originalAuthor);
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