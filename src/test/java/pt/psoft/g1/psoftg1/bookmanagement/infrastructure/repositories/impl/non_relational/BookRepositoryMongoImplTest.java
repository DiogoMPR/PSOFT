package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookMongoMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookCountDTO;
import pt.psoft.g1.psoftg1.bookmanagement.services.SearchBooksQuery;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookRepositoryMongoImplTest {

    @Mock
    private SpringDataBookMongoRepository mongoRepo;

    @Mock
    private BookMongoMapper mapper;

    @InjectMocks
    private BookRepositoryMongoImpl repository;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void findByIsbn_ReturnsBook_WhenFound() {
            BookMongoDataModel dataModel = mock(BookMongoDataModel.class);
            Book domainBook = mock(Book.class);

            when(mongoRepo.findByIsbn("9781234567890")).thenReturn(Optional.of(dataModel));
            when(mapper.toDomain(dataModel)).thenReturn(domainBook);

            Optional<Book> result = repository.findByIsbn("9781234567890");

            assertTrue(result.isPresent());
            assertEquals(domainBook, result.get());
            verify(mongoRepo).findByIsbn("9781234567890");
            verify(mapper).toDomain(dataModel);
        }

        @Test
        void findByIsbn_ReturnsEmpty_WhenNotFound() {
            when(mongoRepo.findByIsbn("notfound")).thenReturn(Optional.empty());

            Optional<Book> result = repository.findByIsbn("notfound");

            assertTrue(result.isEmpty());
            verify(mongoRepo).findByIsbn("notfound");
            verifyNoInteractions(mapper);
        }

        @Test
        void findAll_ReturnsMappedBooksList() {
            BookMongoDataModel dm1 = mock(BookMongoDataModel.class);
            BookMongoDataModel dm2 = mock(BookMongoDataModel.class);
            Book book1 = mock(Book.class);
            Book book2 = mock(Book.class);

            when(mongoRepo.findAll()).thenReturn(List.of(dm1, dm2));
            when(mapper.toDomain(dm1)).thenReturn(book1);
            when(mapper.toDomain(dm2)).thenReturn(book2);

            List<Book> result = repository.findAll();

            assertEquals(2, result.size());
            assertTrue(result.containsAll(List.of(book1, book2)));
            verify(mongoRepo).findAll();
            verify(mapper, times(2)).toDomain(any());
        }

        @Test
        void save_ConvertsToDataModelAndBack() {
            Book book = mock(Book.class);
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            BookMongoDataModel savedDm = mock(BookMongoDataModel.class);
            Book mappedBack = mock(Book.class);

            when(mapper.toDataModel(book)).thenReturn(dm);
            when(mongoRepo.save(dm)).thenReturn(savedDm);
            when(mapper.toDomain(savedDm)).thenReturn(mappedBack);

            Book result = repository.save(book);

            assertEquals(mappedBack, result);
            verify(mapper).toDataModel(book);
            verify(mongoRepo).save(dm);
            verify(mapper).toDomain(savedDm);
        }

        @Test
        void deleteById_DelegatesToMongoRepo() {
            repository.deleteById("123");

            verify(mongoRepo).deleteById("123");
            verifyNoMoreInteractions(mongoRepo);
        }

        @Test
        void findById_ReturnsMappedBook_WhenExists() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            Book book = mock(Book.class);

            when(mongoRepo.findById("b1")).thenReturn(Optional.of(dm));
            when(mapper.toDomain(dm)).thenReturn(book);

            Optional<Book> result = repository.findById("b1");

            assertTrue(result.isPresent());
            assertEquals(book, result.get());
        }

        @Test
        void findById_ReturnsEmpty_WhenNotExists() {
            when(mongoRepo.findById("unknown")).thenReturn(Optional.empty());

            Optional<Book> result = repository.findById("unknown");

            assertTrue(result.isEmpty());
            verifyNoInteractions(mapper);
        }

        @Test
        void findByGenre_ReturnsMappedBooks() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            Book book = mock(Book.class);

            when(mongoRepo.findByGenre("Sci-Fi")).thenReturn(List.of(dm));
            when(mapper.toDomain(dm)).thenReturn(book);

            List<Book> result = repository.findByGenre("Sci-Fi");

            assertEquals(1, result.size());
            assertEquals(book, result.get(0));
            verify(mongoRepo).findByGenre("Sci-Fi");
        }

        @Test
        void findByAuthorNumber_ReturnsMappedBooks() {
            BookMongoDataModel dm = mock(BookMongoDataModel.class);
            Book book = mock(Book.class);

            when(mongoRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(List.of(dm));
            when(mapper.toDomain(dm)).thenReturn(book);

            List<Book> result = repository.findByAuthorNumber("FGHJKFSDF");

            assertEquals(1, result.size());
            assertEquals(book, result.get(0));
            verify(mongoRepo).findByAuthorNumber("FGHJKFSDF");
        }

        @Test
        void delete_DoesNothing_WhenCalled() {
            repository.delete(mock(Book.class));
        }

        @Test
        void findTop5BooksLent_ReturnsNull_WhenNotImplemented() {
            Page<BookCountDTO> result = repository.findTop5BooksLent(LocalDate.now(), Pageable.unpaged());
            assertNull(result);
        }

        @Test
        void findBooksByAuthorNumber_ReturnsNull_WhenNotImplemented() {
            assertNull(repository.findBooksByAuthorNumber("123"));
        }

        @Test
        void searchBooks_ReturnsNull_WhenNotImplemented() {
            assertNull(repository.searchBooks(new pt.psoft.g1.psoftg1.shared.services.Page(1, 10), new SearchBooksQuery("a","b","c")));
        }

        @Test
        void findByTitle_ReturnsNull_WhenNotImplemented() {
            assertNull(repository.findByTitle("SomeTitle"));
        }

        @Test
        void findByAuthorName_ReturnsNull_WhenNotImplemented() {
            assertNull(repository.findByAuthorName("SomeAuthor"));
        }
    }
}