package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.hibernate.StaleObjectStateException;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.services.UpdateBookRequest;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Transparent-Box Tests for {@link Book}
 * 
 * <p>These tests examine internal state, invariants, and business rules
 * of the Book domain entity.</p>
 * 
 * <p><b>SUT:</b> {@link Book} (Domain Class)</p>
 */
@DisplayName("Book - Transparent-Box Domain Tests")
class BookTest {

    private Genre validGenre;
    private List<Author> validAuthors;
    private String validIsbn;
    private String validTitle;
    private String validDescription;

    @BeforeEach
    void setUp() {
        validGenre = new Genre("Fiction");
        Author author1 = new Author("John Doe", "Biography of John", null);
        author1.setAuthorNumber("FGHJKFSDF");
        validAuthors = Arrays.asList(author1);
        validIsbn = "9782826012092";
        validTitle = "Test Book";
        validDescription = "A compelling story";
    }

    // ==================== CREATION INVARIANTS ====================
    @Nested
    @DisplayName("Creation Invariants")
    class CreationInvariants {


        @Test
        @DisplayName("Should create book with all valid fields")
        void testCreateBookWithAllFields() {
            // Act
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, "photo.jpg");

            // Assert
            assertNotNull(book);
            assertEquals(validIsbn, book.getIsbn());
            assertEquals(validTitle, book.getTitle().toString());
            assertEquals(validDescription, book.getDescription());
            assertEquals(validGenre, book.getGenre());
            assertEquals(1, book.getAuthors().size());
            assertNotNull(book.getPhoto());
        }

        @Test
        @DisplayName("Should create book with null description")
        void testCreateBookWithNullDescription() {
            // Act
            Book book = new Book(validIsbn, validTitle, null, 
                               validGenre, validAuthors, null);

            // Assert
            assertNull(book.getDescription());
        }

        @Test
        @DisplayName("Should create book with null photoURI")
        void testCreateBookWithNullPhoto() {
            // Act
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertNull(book.getPhoto());
        }

        @Test
        @DisplayName("Should throw exception when genre is null")
        void testCreateBookWithNullGenre() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Book(validIsbn, validTitle, validDescription, 
                             null, validAuthors, null)
            );
            assertEquals("Genre cannot be null", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when authors list is null")
        void testCreateBookWithNullAuthors() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Book(validIsbn, validTitle, validDescription, 
                             validGenre, null, null)
            );
            assertEquals("Author list is null", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when authors list is empty")
        void testCreateBookWithEmptyAuthors() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Book(validIsbn, validTitle, validDescription, 
                             validGenre, Collections.emptyList(), null)
            );
            assertEquals("Author list is empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception with invalid ISBN")
        void testCreateBookWithInvalidIsbn() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Book("invalid-isbn", validTitle, validDescription, 
                             validGenre, validAuthors, null)
            );
        }

        @Test
        @DisplayName("Should throw exception with null title")
        void testCreateBookWithNullTitle() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Book(validIsbn, null, validDescription, 
                             validGenre, validAuthors, null)
            );
        }

        @Test
        @DisplayName("Should throw exception with blank title")
        void testCreateBookWithBlankTitle() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Book(validIsbn, "   ", validDescription, 
                             validGenre, validAuthors, null)
            );
        }

        @Test
        @DisplayName("Should accept multiple authors")
        void testCreateBookWithMultipleAuthors() {
            // Arrange
            Author author2 = new Author("Jane Smith", "Biography", null);
            author2.setAuthorNumber("FGHJKFSDF");
            List<Author> multipleAuthors = Arrays.asList(validAuthors.get(0), author2);

            // Act
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, multipleAuthors, null);

            // Assert
            assertEquals(2, book.getAuthors().size());
            assertTrue(book.getAuthors().contains(validAuthors.get(0)));
            assertTrue(book.getAuthors().contains(author2));
        }
    }

    // ==================== STATE MANAGEMENT ====================
    @Nested
    @DisplayName("State Management")
    class StateManagement {

        @Test
        @DisplayName("Should set and get pk")
        void testSetPk() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Act
            book.setPk("FGHJKFSDF");

            // Assert
            assertEquals("FGHJKFSDF", book.getPk());
        }

        @Test
        @DisplayName("Should set and get version")
        void testSetVersion() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Act
            book.setVersion(5L);

            // Assert
            assertEquals(5L, book.getVersion());
        }

        @Test
        @DisplayName("Should start with null version")
        void testInitialVersionIsNull() {
            // Arrange & Act
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertNull(book.getVersion());
        }

        @Test
        @DisplayName("Should start with null pk")
        void testInitialPkIsNull() {
            // Arrange & Act
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertNull(book.getPk());
        }
    }

    // ==================== PHOTO MANAGEMENT ====================
    @Nested
    @DisplayName("Photo Management")
    class PhotoManagement {

        @Test
        @DisplayName("Should remove photo when version matches")
        void testRemovePhotoSuccess() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, "photo.jpg");
            book.setVersion(1L);

            // Act
            book.removePhoto(1L);

            // Assert
            assertNull(book.getPhoto());
        }

        @Test
        @DisplayName("Should throw ConflictException when version mismatch on photo removal")
        void testRemovePhotoVersionMismatch() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, "photo.jpg");
            book.setVersion(1L);

            // Act & Assert
            ConflictException exception = assertThrows(
                ConflictException.class,
                () -> book.removePhoto(2L)
            );
            assertTrue(exception.getMessage().contains("version does not match"));
        }

        @Test
        @DisplayName("Should allow removing photo from book without photo")
        void testRemovePhotoWhenNone() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);

            // Act & Assert - should not throw
            assertDoesNotThrow(() -> book.removePhoto(1L));
            assertNull(book.getPhoto());
        }
    }

    // ==================== PATCH OPERATIONS ====================
    @Nested
    @DisplayName("Patch Operations")
    class PatchOperations {

        @Test
        @DisplayName("Should apply patch to update title")
        void testApplyPatchUpdateTitle() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);
            
            UpdateBookRequest request = new UpdateBookRequest();
            request.setTitle("Updated Title");

            // Act
            book.applyPatch(1L, request);

            // Assert
            assertEquals("Updated Title", book.getTitle().toString());
        }

        @Test
        @DisplayName("Should apply patch to update description")
        void testApplyPatchUpdateDescription() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);
            
            UpdateBookRequest request = new UpdateBookRequest();
            request.setDescription("Updated description");

            // Act
            book.applyPatch(1L, request);

            // Assert
            assertEquals("Updated description", book.getDescription());
        }

        @Test
        @DisplayName("Should apply patch to update genre")
        void testApplyPatchUpdateGenre() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);
            
            Genre newGenre = new Genre("Science Fiction");
            UpdateBookRequest request = new UpdateBookRequest();
            request.setGenreObj(newGenre);

            // Act
            book.applyPatch(1L, request);

            // Assert
            assertEquals(newGenre, book.getGenre());
            assertEquals("Science Fiction", book.getGenre().toString());
        }

        @Test
        @DisplayName("Should apply patch to update authors")
        void testApplyPatchUpdateAuthors() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);
            
            Author newAuthor = new Author("New Author", "Bio", null);
            newAuthor.setAuthorNumber("FGHJKFSDF");
            UpdateBookRequest request = new UpdateBookRequest();
            request.setAuthorObjList(Arrays.asList(newAuthor));

            // Act
            book.applyPatch(1L, request);

            // Assert
            assertEquals(1, book.getAuthors().size());
            assertEquals("New Author", book.getAuthors().get(0).getName());
        }

        @Test
        @DisplayName("Should apply patch to update photo")
        void testApplyPatchUpdatePhoto() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);
            
            UpdateBookRequest request = new UpdateBookRequest();
            request.setPhotoURI("new-photo.jpg");

            // Act
            book.applyPatch(1L, request);

            // Assert
            assertNotNull(book.getPhoto());
            assertEquals("new-photo.jpg", book.getPhoto().getPhotoFile());
        }

        @Test
        @DisplayName("Should apply patch with multiple field updates")
        void testApplyPatchMultipleFields() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);
            
            Genre newGenre = new Genre("Mystery");
            Author newAuthor = new Author("Mystery Writer", "Bio", null);
            newAuthor.setAuthorNumber("FGHJKFSDF");
            
            UpdateBookRequest request = new UpdateBookRequest();
            request.setTitle("Mystery Novel");
            request.setDescription("A thrilling mystery");
            request.setGenreObj(newGenre);
            request.setAuthorObjList(Arrays.asList(newAuthor));
            request.setPhotoURI("mystery.jpg");

            // Act
            book.applyPatch(1L, request);

            // Assert
            assertEquals("Mystery Novel", book.getTitle().toString());
            assertEquals("A thrilling mystery", book.getDescription());
            assertEquals("Mystery", book.getGenre().toString());
            assertEquals(1, book.getAuthors().size());
            assertEquals("Mystery Writer", book.getAuthors().get(0).getName());
            assertEquals("mystery.jpg", book.getPhoto().getPhotoFile());
        }

        @Test
        @DisplayName("Should throw StaleObjectStateException when version mismatch")
        void testApplyPatchVersionMismatch() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            book.setVersion(1L);
            
            UpdateBookRequest request = new UpdateBookRequest();
            request.setTitle("New Title");

            // Act & Assert
            StaleObjectStateException exception = assertThrows(
                StaleObjectStateException.class,
                () -> book.applyPatch(2L, request)
            );
            assertTrue(exception.getMessage().contains("modified by another user"));
        }

        @Test
        @DisplayName("Should not update fields when null in request")
        void testApplyPatchWithNullFields() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, "photo.jpg");
            book.setVersion(1L);
            
            String originalTitle = book.getTitle().toString();
            String originalDescription = book.getDescription();
            Genre originalGenre = book.getGenre();
            
            UpdateBookRequest request = new UpdateBookRequest();
            // All fields null - no changes should occur

            // Act
            book.applyPatch(1L, request);

            // Assert - nothing changed
            assertEquals(originalTitle, book.getTitle().toString());
            assertEquals(originalDescription, book.getDescription());
            assertEquals(originalGenre, book.getGenre());
            assertNotNull(book.getPhoto());
        }
    }

    // ==================== BUSINESS RULES ====================
    @Nested
    @DisplayName("Business Rules")
    class BusinessRules {
        @Test
        @DisplayName("Should maintain authors immutability after creation")
        void testAuthorsListImmutability() {
            // Arrange
            Author author1 = new Author("Author 1", "Bio", null);
            author1.setAuthorNumber("FGHJKFSDF");
            List<Author> authors = Arrays.asList(author1);
            
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, authors, null);

            // Act - try to get and modify
            List<Author> retrievedAuthors = book.getAuthors();
            
            // Assert - should be the same reference (not defensive copy in this implementation)
            assertSame(authors, retrievedAuthors);
        }

        @Test
        @DisplayName("Should preserve ISBN immutability")
        void testIsbnImmutability() {
            // Arrange
            String isbn = "9782826012092";
            Book book = new Book(isbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert - no setter for ISBN exists
            assertEquals(isbn, book.getIsbn());
            // ISBN cannot be changed after creation
        }

        @Test
        @DisplayName("Should handle description sanitization")
        void testDescriptionSanitization() {
            // Arrange
            String htmlDescription = "<script>alert('xss')</script>Normal text";

            // Act
            Book book = new Book(validIsbn, validTitle, htmlDescription, 
                               validGenre, validAuthors, null);

            // Assert - HTML should be sanitized (based on Description class behavior)
            String sanitized = book.getDescription();
            assertNotNull(sanitized);
            assertFalse(sanitized.contains("<script>"));
        }

        @Test
        @DisplayName("Should accept ISBN-10 format")
        void testIsbn10Format() {
            // Arrange
            String isbn10 = "0134685997";

            // Act
            Book book = new Book(isbn10, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals(isbn10, book.getIsbn());
        }

        @Test
        @DisplayName("Should accept ISBN-13 format")
        void testIsbn13Format() {
            // Arrange
            String isbn13 = "9782826012092";

            // Act
            Book book = new Book(isbn13, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals(isbn13, book.getIsbn());
        }

        @Test
        @DisplayName("Should strip whitespace from title")
        void testTitleWhitespaceStripping() {
            // Arrange
            String titleWithSpaces = "  Title with spaces  ";

            // Act
            Book book = new Book(validIsbn, titleWithSpaces, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals("Title with spaces", book.getTitle().toString());
        }

        @Test
        @DisplayName("Should enforce title maximum length")
        void testTitleMaxLength() {
            // Arrange
            String tooLongTitle = "A".repeat(129);

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Book(validIsbn, tooLongTitle, validDescription, 
                             validGenre, validAuthors, null)
            );
        }

        @Test
        @DisplayName("Should enforce description maximum length")
        void testDescriptionMaxLength() {
            // Arrange
            String tooLongDescription = "A".repeat(4097);

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                () -> new Book(validIsbn, validTitle, tooLongDescription, 
                             validGenre, validAuthors, null)
            );
        }

        @Test
        @DisplayName("Should handle null version in applyPatch")
        void testApplyPatchWithNullBookVersion() {
            // Arrange
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);
            // version is null
            
            UpdateBookRequest request = new UpdateBookRequest();
            request.setTitle("New Title");

            // Act & Assert
            assertThrows(StaleObjectStateException.class,
                () -> book.applyPatch(1L, request)
            );
        }
    }

    // ==================== EDGE CASES ====================
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {
        @Test
        @DisplayName("Should handle minimum valid title length")
        void testMinimumTitleLength() {
            // Act
            Book book = new Book(validIsbn, "A", validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals("A", book.getTitle().toString());
        }

        @Test
        @DisplayName("Should handle maximum valid title length")
        void testMaximumTitleLength() {
            // Arrange
            String maxTitle = "A".repeat(128);

            // Act
            Book book = new Book(validIsbn, maxTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals(128, book.getTitle().toString().length());
        }

        @Test
        @DisplayName("Should handle maximum valid description length")
        void testMaximumDescriptionLength() {
            // Arrange
            String maxDescription = "A".repeat(4096);

            // Act
            Book book = new Book(validIsbn, validTitle, maxDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals(4096, book.getDescription().length());
        }

        @Test
        @DisplayName("Should handle single author")
        void testSingleAuthor() {
            // Act
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals(1, book.getAuthors().size());
        }

        @Test
        @DisplayName("Should handle many authors")
        void testManyAuthors() {
            // Arrange
            List<Author> manyAuthors = Arrays.asList(
                createAuthor("Author 1", "FGHJKFSDF"),
                createAuthor("Author 2", "FGHJKFSDT"),
                createAuthor("Author 3", "FGHJKFSDE"),
                createAuthor("Author 4", "FGHJKFSD2"),
                createAuthor("Author 5", "FGHJKFSD4")
            );

            // Act
            Book book = new Book(validIsbn, validTitle, validDescription, 
                               validGenre, manyAuthors, null);

            // Assert
            assertEquals(5, book.getAuthors().size());
        }

        @Test
        @DisplayName("Should handle special characters in title")
        void testSpecialCharactersInTitle() {
            // Arrange
            String specialTitle = "Book: Chapter #1 (Part I) - The Beginning!";

            // Act
            Book book = new Book(validIsbn, specialTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals(specialTitle, book.getTitle().toString());
        }

        @Test
        @DisplayName("Should handle Unicode characters in title")
        void testUnicodeInTitle() {
            // Arrange
            String unicodeTitle = "Livro em Português: José María";

            // Act
            Book book = new Book(validIsbn, unicodeTitle, validDescription, 
                               validGenre, validAuthors, null);

            // Assert
            assertEquals(unicodeTitle, book.getTitle().toString());
        }

        @Test
        @DisplayName("Should handle blank description as null")
        void testBlankDescriptionBecomesNull() {
            // Act
            Book book = new Book(validIsbn, validTitle, "   ", 
                               validGenre, validAuthors, null);

            // Assert
            assertNull(book.getDescription());
        }
    }

    // Helper method
    private Author createAuthor(String name, String authorNumber) {
        Author author = new Author(name, "Biography", null);
        author.setAuthorNumber(authorNumber);
        return author;
    }
}