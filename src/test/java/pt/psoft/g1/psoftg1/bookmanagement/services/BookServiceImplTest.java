package pt.psoft.g1.psoftg1.bookmanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IIdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookServiceImplTest {

        @Mock
        private BookRepository bookRepository;
        @Mock private GenreRepository genreRepository;
        @Mock private AuthorRepository authorRepository;
        @Mock private PhotoRepository photoRepository;
        @Mock private ReaderRepository readerRepository;
        @Mock private IIdGenerationStrategyFactory idGenerationStrategyFactory;
        @Mock private IIdGenerationStrategy idGenerationStrategy;

        @InjectMocks
        private BookServiceImpl service;

        @BeforeEach
        void setup() {
            MockitoAnnotations.openMocks(this);
        }

        // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
        @Nested
        class OpaqueBoxTests {

            @Test
            void shouldThrowWhenBookAlreadyExists() {
                CreateBookRequest request = mock(CreateBookRequest.class);
                when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(mock(Book.class)));

                assertThrows(ConflictException.class, () -> service.create(request, "123"));
            }

            @Test
            void shouldCreateBookSuccessfully() {
                CreateBookRequest request = mock(CreateBookRequest.class);
                when(bookRepository.findByIsbn("9780306406157")).thenReturn(Optional.empty());
                when(request.getAuthors()).thenReturn(List.of("A1"));
                when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(mock(Author.class)));
                when(request.getGenre()).thenReturn("Fiction");
                when(genreRepository.findByString("Fiction")).thenReturn(Optional.of(mock(Genre.class)));
                when(request.getTitle()).thenReturn("Some Title");
                when(request.getDescription()).thenReturn("Some Description");
                when(request.getPhoto()).thenReturn(null);
                when(request.getPhotoURI()).thenReturn(null);

                when(idGenerationStrategyFactory.createStrategy()).thenReturn(idGenerationStrategy);
                when(idGenerationStrategy.generateId()).thenReturn("PK123");
                when(bookRepository.save(any(Book.class))).thenReturn(mock(Book.class));

                Book result = service.create(request, "9780306406157");

                assertNotNull(result);
                verify(bookRepository).save(any(Book.class));
            }

            @Test
            void shouldThrowConflictIfExists() {
                CreateBookRequest request = mock(CreateBookRequest.class);
                when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(mock(Book.class)));

                assertThrows(ConflictException.class, () -> service.create(request, "123"));
                verify(bookRepository, never()).save(any());
            }

            @Test
            void shouldThrowIfGenreNotFound() {
                CreateBookRequest request = mock(CreateBookRequest.class);
                when(bookRepository.findByIsbn("123")).thenReturn(Optional.empty());
                when(request.getAuthors()).thenReturn(List.of());
                when(request.getGenre()).thenReturn("Missing");
                when(genreRepository.findByString("Missing")).thenReturn(Optional.empty());

                assertThrows(NotFoundException.class, () -> service.create(request, "123"));
            }

            @Test
            void shouldThrowWhenUpdatingInvalidGenre() {
                UpdateBookRequest request = mock(UpdateBookRequest.class);
                Book mockBook = mock(Book.class);
                when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(mockBook));
                when(request.getIsbn()).thenReturn("123");
                when(request.getGenre()).thenReturn("Nonexistent");
                when(genreRepository.findByString("Nonexistent")).thenReturn(Optional.empty());

                assertThrows(NotFoundException.class, () -> service.update(request, "1"));
            }

            @Test
            void shouldFindBooksByTitle() {
                when(bookRepository.findByTitle("Test")).thenReturn(List.of(mock(Book.class)));
                var result = service.findByTitle("Test");
                assertEquals(1, result.size());
            }

            @Test
            void shouldFindByGenre() {
                when(bookRepository.findByGenre("Fiction")).thenReturn(List.of(mock(Book.class)));
                var result = service.findByGenre("Fiction");
                assertEquals(1, result.size());
            }

            @Test
            void shouldFindByAuthorName() {
                when(bookRepository.findByAuthorName("John%")).thenReturn(List.of(mock(Book.class)));
                var result = service.findByAuthorName("John");
                assertEquals(1, result.size());
            }

            @Test
            void shouldFindBookByIsbn() {
                Book mockBook = mock(Book.class);
                when(bookRepository.findByIsbn("999")).thenReturn(Optional.of(mockBook));
                var result = service.findByIsbn("999");
                assertEquals(mockBook, result);
            }

            @Test
            void shouldThrowWhenNotFoundByIsbn() {
                when(bookRepository.findByIsbn("999")).thenReturn(Optional.empty());
                assertThrows(NotFoundException.class, () -> service.findByIsbn("999"));
            }

            @Test
            void shouldSearchBooksWithDefaults() {
                var mockResult = List.of(mock(Book.class));
                when(bookRepository.searchBooks(any(), any())).thenReturn(mockResult);
                var result = service.searchBooks(null, null);
                assertEquals(1, result.size());
            }

            @Test
            void shouldThrowWhenUpdatingWithInvalidGenre() {
                UpdateBookRequest request = mock(UpdateBookRequest.class);
                when(request.getIsbn()).thenReturn("123");
                when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(mock(Book.class)));
                when(request.getGenre()).thenReturn("Nonexistent");
                when(genreRepository.findByString("Nonexistent")).thenReturn(Optional.empty());

                assertThrows(NotFoundException.class, () -> service.update(request, "1"));
            }

            @Test
            void shouldUpdateBookSuccessfully() {
                UpdateBookRequest request = mock(UpdateBookRequest.class);
                Book book = mock(Book.class);
                Genre genre = mock(Genre.class);

                when(request.getIsbn()).thenReturn("123");
                when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(book));
                when(genreRepository.findByString(any())).thenReturn(Optional.of(genre));

                Book result = service.update(request, "1");

                assertEquals(book, result);
                verify(bookRepository).save(book);
            }

            @Test
            void shouldFindTop5BooksLent() {
                Page<BookCountDTO> mockPage = mock(Page.class);
                when(bookRepository.findTop5BooksLent(any(LocalDate.class), any(Pageable.class)))
                        .thenReturn(mockPage);
                when(mockPage.getContent()).thenReturn(List.of(new BookCountDTO()));

                List<BookCountDTO> result = service.findTop5BooksLent();

                assertEquals(1, result.size());
                verify(bookRepository).findTop5BooksLent(any(LocalDate.class), any(Pageable.class));
            }

            @Test
            void shouldThrowWhenPhotoNotFound() {
                Book book = mock(Book.class);
                when(book.getPhoto()).thenThrow(NullPointerException.class);
                when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(book));

                assertThrows(NotFoundException.class, () -> service.removeBookPhoto("123", 1L));
            }

            @Test
            void shouldThrowWhenReaderNotFound() {
                when(readerRepository.findByReaderNumber("R1")).thenReturn(Optional.empty());
                assertThrows(NotFoundException.class, () -> service.getBooksSuggestionsForReader("R1"));
            }

            @Test
            void shouldThrowWhenReaderHasNoInterests() {
                ReaderDetails details = mock(ReaderDetails.class);
                when(details.getInterestList()).thenReturn(List.of());
                when(readerRepository.findByReaderNumber("R1")).thenReturn(Optional.of(details));

                assertThrows(NotFoundException.class, () -> service.getBooksSuggestionsForReader("R1"));
            }

            @Test
            void shouldSearchBooksWhenPageAndQueryNull() {
                when(bookRepository.searchBooks(any(), any())).thenReturn(List.of(mock(Book.class)));

                List<Book> result = service.searchBooks(null, null);

                assertEquals(1, result.size());
            }
        }
    }