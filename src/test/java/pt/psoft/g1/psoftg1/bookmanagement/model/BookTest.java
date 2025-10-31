package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.hibernate.StaleObjectStateException;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.services.UpdateBookRequest;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateValidBook() {
            Genre genre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Test Title", "A test book", genre, List.of(author), "photo.jpg");

            assertEquals("9780134685991", book.getIsbn());
            assertEquals("Test Title", book.getTitle().toString());
            assertEquals("A test book", book.getDescription());
            assertEquals(1, book.getAuthors().size());
        }

        @Test
        void shouldThrowWhenGenreIsNull() {
            Author author = mock(Author.class);
            assertThrows(IllegalArgumentException.class,
                    () -> new Book("9780134685991", "Title", "Desc", null, List.of(author), null));
        }

        @Test
        void shouldThrowWhenAuthorsIsNull() {
            Genre genre = mock(Genre.class);
            assertThrows(IllegalArgumentException.class,
                    () -> new Book("9780134685991", "Title", "Desc", genre, null, null));
        }

        @Test
        void shouldThrowWhenAuthorsIsEmpty() {
            Genre genre = mock(Genre.class);
            assertThrows(IllegalArgumentException.class,
                    () -> new Book("9780134685991", "Title", "Desc", genre, Collections.emptyList(), null));
        }

        @Test
        void shouldRemovePhotoWhenVersionMatches() {
            Genre genre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Title", "Desc", genre, List.of(author), "photo.jpg");
            book.setVersion(1L);

            assertDoesNotThrow(() -> book.removePhoto(1L));
        }

        @Test
        void shouldThrowConflictWhenVersionMismatch() {
            Genre genre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Title", "Desc", genre, List.of(author), "photo.jpg");
            book.setVersion(2L);

            assertThrows(ConflictException.class, () -> book.removePhoto(1L));
        }

        @Test
        void shouldApplyPatchSuccessfully() {
            Genre genre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Old Title", "Old Desc", genre, List.of(author), "old.jpg");
            book.setVersion(5L);

            Genre newGenre = mock(Genre.class);
            Author newAuthor = mock(Author.class);
            UpdateBookRequest request = mock(UpdateBookRequest.class);
            when(request.getTitle()).thenReturn("New Title");
            when(request.getDescription()).thenReturn("New Desc");
            when(request.getGenreObj()).thenReturn(newGenre);
            when(request.getAuthorObjList()).thenReturn(List.of(newAuthor));
            when(request.getPhotoURI()).thenReturn("new.jpg");

            assertDoesNotThrow(() -> book.applyPatch(5L, request));
            assertEquals("New Title", book.getTitle().toString());
            assertEquals("New Desc", book.getDescription());
            assertEquals(newGenre, book.getGenre());
            assertEquals(1, book.getAuthors().size());
        }

        @Test
        void shouldThrowWhenApplyPatchWithVersionMismatch() {
            Genre genre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Old Title", "Old Desc", genre, List.of(author), "old.jpg");
            book.setVersion(2L);

            UpdateBookRequest request = mock(UpdateBookRequest.class);

            assertThrows(StaleObjectStateException.class,
                    () -> book.applyPatch(1L, request));
        }

        @Test
        void shouldReturnNullWhenDescriptionIsNotSet() {
            Genre genre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Title", null, genre, List.of(author), null);

            assertNull(book.getDescription());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        @Test
        void shouldSetPkAndVersion() {
            Book book = new Book();
            book.setPk("B001");
            book.setVersion(10L);

            assertEquals("B001", book.getPk());
            assertEquals(10L, book.getVersion());
        }

        @Test
        void shouldAllowManualFieldSetup() throws Exception {
            Book book = new Book();

            var pkField = Book.class.getDeclaredField("pk");
            pkField.setAccessible(true);
            pkField.set(book, "MANUAL123");

            var versionField = Book.class.getDeclaredField("version");
            versionField.setAccessible(true);
            versionField.set(book, 42L);

            assertEquals("MANUAL123", book.getPk());
            assertEquals(42L, book.getVersion());
        }

        @Test
        void shouldUpdatePrivateFieldsInternally() throws Exception {
            Genre genre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Initial Title", "Initial Desc", genre, List.of(author), null);
            book.setVersion(5L);

            UpdateBookRequest request = mock(UpdateBookRequest.class);
            when(request.getTitle()).thenReturn("Changed Title");
            when(request.getDescription()).thenReturn("Changed Desc");

            book.applyPatch(5L, request);

            var titleField = Book.class.getDeclaredField("title");
            titleField.setAccessible(true);
            Object titleValue = titleField.get(book);
            assertTrue(titleValue.toString().contains("Changed Title"));

            var descField = Book.class.getDeclaredField("description");
            descField.setAccessible(true);
            Object descValue = descField.get(book);
            assertTrue(descValue.toString().contains("Changed Desc"));
        }

        @Test
        void shouldUpdateGenreInternally() throws Exception {
            Genre genre = mock(Genre.class);
            Genre newGenre = mock(Genre.class);
            Author author = mock(Author.class);
            Book book = new Book("9780134685991", "Title", "Desc", genre, List.of(author), null);

            var genreField = Book.class.getDeclaredField("genre");
            genreField.setAccessible(true);
            genreField.set(book, newGenre);

            assertEquals(newGenre, book.getGenre());
        }
    }
}