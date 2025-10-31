package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookSQLMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookRepositoryRelationalImplTest {

    @Mock
    private SpringDataBookRepository repo;

    @Mock
    private BookSQLMapper mapper;

    @InjectMocks
    private BookRepositoryRelationalImpl repository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldFindBookByIsbn() {
            BookSQLDataModel dataModel = mock(BookSQLDataModel.class);
            Book domainBook = mock(Book.class);

            when(repo.findByIsbn("9780134685991")).thenReturn(Optional.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainBook);

            Optional<Book> result = repository.findByIsbn("9780134685991");

            assertTrue(result.isPresent());
            assertEquals(domainBook, result.get());
            verify(repo).findByIsbn("9780134685991");
            verify(mapper).toDomain(dataModel);
        }

        @Test
        void shouldReturnEmptyWhenBookNotFoundByIsbn() {
            when(repo.findByIsbn("000")).thenReturn(Optional.empty());
            Optional<Book> result = repository.findByIsbn("000");
            assertTrue(result.isEmpty());
            verify(repo).findByIsbn("000");
        }

        @Test
        void shouldFindBooksByGenre() {
            BookSQLDataModel dm = mock(BookSQLDataModel.class);
            Book book = mock(Book.class);

            when(repo.findByGenre("Programming")).thenReturn(List.of(dm));
            when(mapper.toDomain(dm)).thenReturn(book);

            List<Book> result = repository.findByGenre("Programming");

            assertEquals(1, result.size());
            assertEquals(book, result.get(0));
            verify(repo).findByGenre("Programming");
        }

        @Test
        void shouldFindBooksByTitle() {
            BookSQLDataModel dm = mock(BookSQLDataModel.class);
            Book book = mock(Book.class);

            when(repo.findByTitle("Effective Java")).thenReturn(List.of(dm));
            when(mapper.toDomain(dm)).thenReturn(book);

            List<Book> result = repository.findByTitle("Effective Java");

            assertEquals(1, result.size());
            verify(repo).findByTitle("Effective Java");
            verify(mapper).toDomain(dm);
        }

        @Test
        void shouldFindBooksByAuthorName() {
            BookSQLDataModel dm = mock(BookSQLDataModel.class);
            Book book = mock(Book.class);

            when(repo.findByAuthorName("Joshua Bloch")).thenReturn(List.of(dm));
            when(mapper.toDomain(dm)).thenReturn(book);

            List<Book> result = repository.findByAuthorName("Joshua Bloch");

            assertEquals(1, result.size());
            verify(repo).findByAuthorName("Joshua Bloch");
        }

        @Test
        void shouldFindBooksByAuthorNumber() {
            BookSQLDataModel dm = mock(BookSQLDataModel.class);
            Book book = mock(Book.class);

            when(repo.findBooksByAuthorNumber("A001")).thenReturn(List.of(dm));
            when(mapper.toDomain(dm)).thenReturn(book);

            List<Book> result = repository.findBooksByAuthorNumber("A001");

            assertEquals(1, result.size());
            assertEquals(book, result.get(0));
        }

        @Test
        void shouldSaveBookSuccessfully() {
            Book book = mock(Book.class);
            BookSQLDataModel dm = mock(BookSQLDataModel.class);
            BookSQLDataModel saved = mock(BookSQLDataModel.class);
            Book domainSaved = mock(Book.class);

            when(mapper.toDataModel(book)).thenReturn(dm);
            when(repo.save(dm)).thenReturn(saved);
            when(mapper.toDomain(saved)).thenReturn(domainSaved);

            Book result = repository.save(book);

            assertEquals(domainSaved, result);
            verify(repo).save(dm);
        }

        @Test
        void shouldDeleteBook() {
            Book book = mock(Book.class);
            BookSQLDataModel dm = mock(BookSQLDataModel.class);

            when(mapper.toDataModel(book)).thenReturn(dm);

            repository.delete(book);

            verify(repo).delete(dm);
        }

        @Test
        void shouldFindTop5BooksLent() {
            LocalDate oneYearAgo = LocalDate.now().minusYears(1);
            Pageable pageable = mock(Pageable.class);
            Page<BookCountDTO> page = mock(Page.class);

            when(repo.findTop5BooksLent(oneYearAgo, pageable)).thenReturn(page);

            Page<BookCountDTO> result = repository.findTop5BooksLent(oneYearAgo, pageable);

            assertEquals(page, result);
            verify(repo).findTop5BooksLent(oneYearAgo, pageable);
        }

        @Test
        void shouldThrowWhenSearchBooksCalled() {
            assertThrows(UnsupportedOperationException.class, () ->
                    repository.searchBooks(null, null)
            );
        }
    }
}