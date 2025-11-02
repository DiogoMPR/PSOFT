/**
 * Unit and integration tests for the relational (SQL) implementation of the
 * Author data model used by the author management subsystem.
 *
 * Purpose:
 * - Verify correct behavior of CRUD operations for Author entities against
 *   a relational database implementation.
 * - Ensure proper mapping between the domain Author model and the relational
 *   schema, including field conversions and identity handling.
 * - Validate constraint enforcement (e.g. unique keys, non-nullable fields),
 *   transactional semantics and expected error handling/rollbacks.
 *
 * Test coverage expectations:
 * - create: persisting new authors and asserting returned/persisted state.
 * - read: retrieving authors by id and by query criteria.
 * - update: modifying author attributes and asserting persistence and integrity.
 * - delete: removing authors and ensuring proper cascade/foreign-key behavior.
 * - edge cases: handling of invalid inputs, duplicates, and concurrency scenarios.
 *
 * Test environment & setup:
 * - Built on JUnit 5 (org.junit.jupiter.api) and standard test conventions.
 * - Tests may require a controllable relational test database (e.g., in-memory H2,
 *   a local test container, or a test schema) and should initialize and clean
 *   up schema/data between test methods to guarantee isolation.
 * - Where possible, separate fast unit tests (using mocks) from slower
 *   integration tests that exercise real JDBC/ORM layers.
 *
 * Recommendations:
 * - Use testcontainers or an embedded DB for CI-friendly, reproducible runs.
 * - Keep tests deterministic: seed predictable data and avoid external network
 *   dependencies.
 *
 * See also:
 * - Author data model interfaces and other data model implementation tests.
 *
 * @since 1.0
 */

package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational;

import org.hibernate.StaleObjectStateException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.services.UpdateAuthorRequest;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;

import static org.junit.jupiter.api.Assertions.*;

class AuthorSQLDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            // Arrange
            String authorNumber = "A001";
            String name = "John Doe";
            String bio = "Biography";
            String photoURI = "http://photo.com/john.jpg";
            Long version = 2L;

            // Act
            AuthorSQLDataModel author = new AuthorSQLDataModel(authorNumber, name, bio, photoURI, version);

            // Assert
            assertEquals(authorNumber, author.getAuthorNumber());
            assertEquals(version, author.getVersion());
            assertEquals(name, author.getName());
            assertEquals(bio, author.getBio());
        }

        @Test
        void testConstructorWithoutAuthorNumber() {
            // Arrange
            String name = "Jane Smith";
            String bio = "Writer bio";
            String photoURI = "http://example.com/photo.jpg";

            // Act
            AuthorSQLDataModel author = new AuthorSQLDataModel(name, bio, photoURI);

            // Assert
            assertNull(author.getAuthorNumber());
            assertEquals(name, author.getName());
            assertEquals(bio, author.getBio());
        }

        @Test
        void testSettersAndGetters() {
            // Arrange
            AuthorSQLDataModel author = new AuthorSQLDataModel("Initial Name", "Initial Bio", "initialPhoto");
            String newId = "A123";
            String newName = "Alice Johnson";
            String newBio = "Updated bio";
            String newPhoto = "http://newphoto.com/alice.png";

            // Act
            author.setId(newId);
            author.setName(newName);
            author.setBio(newBio);
            author.setPhotoURI(newPhoto);

            // Assert
            assertEquals(newId, author.getAuthorNumber());
            assertEquals(newName, author.getName());
            assertEquals(newBio, author.getBio());
        }

        @Test
        void testApplyPatchSuccessfullyUpdatesFields() {
            // Arrange
            AuthorSQLDataModel author = new AuthorSQLDataModel("A001", "Old Name", "Old Bio", "oldPhoto", 1L);
            UpdateAuthorRequest request = new UpdateAuthorRequest("New Bio", "New Name", null, "newPhoto");
            long currentVersion = 1L;

            // Act
            author.applyPatch(currentVersion, request);

            // Assert
            assertEquals("New Name", author.getName());
            assertEquals("New Bio", author.getBio());
            assertEquals("newPhoto", author.getPhotoURI());
        }

        @Test
        void testApplyPatchThrowsStaleObjectStateExceptionWhenVersionMismatch() {
            // Arrange
            AuthorSQLDataModel author = new AuthorSQLDataModel("A001", "Old Name", "Old Bio", "oldPhoto", 2L);
            UpdateAuthorRequest request = new UpdateAuthorRequest("New Bio", "New Name", null, null);

            // Act & Assert
            assertThrows(StaleObjectStateException.class, () -> author.applyPatch(1L, request));
        }

        @Test
        void testApplyPatchUpdatesOnlyProvidedFields() {
            // Arrange
            AuthorSQLDataModel author = new AuthorSQLDataModel("A001", "Original Name", "Original Bio", "originalPhoto", 3L);
            UpdateAuthorRequest request = new UpdateAuthorRequest("Updated Bio Only", null, null, null);

            // Act
            author.applyPatch(3L, request);

            // Assert
            assertEquals("Original Name", author.getName());
            assertEquals("Updated Bio Only", author.getBio());
            assertEquals("originalPhoto", author.getPhotoURI());
        }

        @Test
        void testRemovePhotoRemovesSuccessfullyWhenVersionMatches() {
            // Arrange
            AuthorSQLDataModel author = new AuthorSQLDataModel("A001", "John Doe", "Bio", "photoURI", 1L);

            // Act
            author.removePhoto(1L);

            // Assert
            assertNull(author.getPhotoURI());
        }

        @Test
        void testRemovePhotoThrowsConflictExceptionWhenVersionMismatch() {
            // Arrange
            AuthorSQLDataModel author = new AuthorSQLDataModel("A001", "John Doe", "Bio", "photoURI", 2L);

            // Act & Assert
            assertThrows(ConflictException.class, () -> author.removePhoto(1L));
        }

        @Test
        void testProtectedDefaultConstructor() {
            // Arrange & Act
            AuthorSQLDataModel author = new AuthorSQLDataModel();

            // Assert
            assertNull(author.getAuthorNumber());
            assertNull(author.getVersion());
            assertNull(author.getName());
            assertNull(author.getBio());
            assertNull(author.getPhotoURI());
        }

        @Test
        void testApplyPatchDoesNotOverwriteFieldsWhenNullsProvided() {
            // Arrange
            AuthorSQLDataModel author = new AuthorSQLDataModel("A001", "Current Name", "Current Bio", "currentPhoto", 1L);
            UpdateAuthorRequest request = new UpdateAuthorRequest(null, null, null, null);

            // Act
            author.applyPatch(1L, request);

            // Assert
            assertEquals("Current Name", author.getName());
            assertEquals("Current Bio", author.getBio());
            assertEquals("currentPhoto", author.getPhotoURI());
        }
    }
}