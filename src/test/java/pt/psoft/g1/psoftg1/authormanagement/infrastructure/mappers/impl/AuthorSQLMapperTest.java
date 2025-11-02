/**
 * Unit tests for {@code AuthorSQLMapper} using an opaque-box (black-box) testing approach.
 *
 * <p>These tests verify the external behavior of the mapper that converts between the
 * domain model {@code Author} and the relational data model {@code AuthorSQLDataModel}.
 * The focus is on input/output correctness and null-safety rather than implementation details.</p>
 *
 * Test cases covered:
 * <ul>
 *   <li>{@code testToDataModel_WithValidAuthor_ReturnsCorrectDataModel}:
 *       ensures that a fully populated {@code Author} is converted into an
 *       {@code AuthorSQLDataModel} with matching identifier, name, bio, photo URI and version.</li>
 *   <li>{@code testToDataModel_WithNullAuthor_ReturnsNull}:
 *       verifies that passing {@code null} to the mapper's toDataModel method yields {@code null}
 *       (null propagation / null-safety).</li>
 *   <li>{@code testToDomain_WithValidDataModel_ReturnsCorrectDomainObject}:
 *       ensures that a fully populated {@code AuthorSQLDataModel} is converted into a domain
 *       {@code Author} preserving identifier, name, bio, photo URI and version.</li>
 *   <li>{@code testToDomain_WithNullDataModel_ReturnsNull}:
 *       verifies that passing {@code null} to the mapper's toDomain method yields {@code null}.</li>
 *   <li>{@code testToDomain_AndBackToDataModel_PreservesAllValues}:
 *       validates round-trip consistency: converting an {@code Author} to a data model and back
 *       preserves all significant fields (identifier, name, bio, photo URI and version).</li>
 * </ul>
 *
 * Implementation notes and assumptions:
 * <ul>
 *   <li>Tests use JUnit 5 (Jupiter).</li>
 *   <li>Assertions assume that {@code Author} and {@code AuthorSQLDataModel} expose standard
 *       getters/setters for author number (identifier), name, bio, photo URI and version.</li>
 *   <li>The mapper is expected to be deterministic and side-effect free for the tested inputs.</li>
 *   <li>The tests intentionally avoid knowledge of internal mapper internals and focus on observable behavior.</li>
 * </ul>
 */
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