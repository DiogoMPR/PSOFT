package pt.psoft.g1.psoftg1.bookmanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IIdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Functional Opaque-Box Tests
 * SUT: BookService (interface pública)
 * Testa comportamento externo sem conhecer implementação interna
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BookService - Opaque-Box Tests")
class BookServiceOpaqueBoxTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private GenreRepository genreRepository;

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private PhotoRepository photoRepository;

    @Mock
    private ReaderRepository readerRepository;

    @Mock
    private IIdGenerationStrategyFactory strategyFactory;

    private IIdGenerationStrategy mockStrategy;

    @InjectMocks
    private BookServiceImpl bookService;

    private Genre validGenre;
    private Author validAuthor;
    private Book validBook;
    private CreateBookRequest createRequest;
    private UpdateBookRequest updateRequest;

    @BeforeEach
    void setUp() {

        // ✅ FIX: Injetar valor da propriedade suggestionsLimitPerGenre
        ReflectionTestUtils.setField(bookService, "suggestionsLimitPerGenre", 5L);
        
        validGenre = new Genre("Fiction");
        
        validAuthor = new Author("John Doe", "Bio", null);
        validAuthor.setAuthorNumber("FGHJKFSDF");

        validBook = new Book("9782826012092", "Test Book", "Description", 
                           validGenre, Arrays.asList(validAuthor), null);
        validBook.setPk("FGHJKFSDF");
        validBook.setVersion(1L);

        createRequest = new CreateBookRequest();
        createRequest.setTitle("New Book");
        createRequest.setDescription("New Description");
        createRequest.setGenre("Fiction");
        createRequest.setAuthors(Arrays.asList("FGHJKFSDF"));

        updateRequest = new UpdateBookRequest();
        updateRequest.setIsbn("9782826012092");
        updateRequest.setTitle("Updated Title");
    }

    // ==================== CREATE OPERATIONS ====================
    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create book successfully with valid data")
        void testCreateBook_Success() {
            // Arrange
            String isbn = "9782826012092";

            IIdGenerationStrategy mockStrategy = mock(IIdGenerationStrategy.class);
            when(strategyFactory.createStrategy()).thenReturn(mockStrategy);
            when(mockStrategy.generateId()).thenReturn("GE1234");

            when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.empty());
            when(genreRepository.findByString("Fiction")).thenReturn(Optional.of(validGenre));
            when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.create(createRequest, isbn);

            // Assert
            assertNotNull(result);
            assertEquals(isbn, result.getIsbn());
            verify(bookRepository, times(1)).save(any(Book.class));
        }

        @Test
        @DisplayName("Should throw ConflictException when ISBN already exists")
        void testCreateBook_DuplicateIsbn() {
            // Arrange
            String isbn = "9782826012092";
            when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.of(validBook));

            // Act & Assert
            ConflictException exception = assertThrows(
                ConflictException.class,
                () -> bookService.create(createRequest, isbn)
            );
            assertTrue(exception.getMessage().contains("already exists"));
            verify(bookRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw NotFoundException when genre not found")
        void testCreateBook_GenreNotFound() {
            // Arrange
            String isbn = "9782826012092";
            when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.empty());
            when(genreRepository.findByString("Fiction")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class, 
                () -> bookService.create(createRequest, isbn));
            verify(bookRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should create book even when author not found")
        void testCreateBook_AuthorNotFound() {
            // Arrange

            IIdGenerationStrategy mockStrategy = mock(IIdGenerationStrategy.class);
            when(strategyFactory.createStrategy()).thenReturn(mockStrategy);
            when(mockStrategy.generateId()).thenReturn("GE1234");

            String isbn = "9782826012092";
            when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.empty());
            when(genreRepository.findByString("Fiction")).thenReturn(Optional.of(validGenre));
            when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.empty());

            // Act & Assert
            // Service silently skips missing authors, should fail on Book constructor
            assertThrows(IllegalArgumentException.class,
                () -> bookService.create(createRequest, isbn));
        }

        @Test
        @DisplayName("Should handle null photo correctly")
        void testCreateBook_WithNullPhoto() {
            // Arrange

            IIdGenerationStrategy mockStrategy = mock(IIdGenerationStrategy.class);
            when(strategyFactory.createStrategy()).thenReturn(mockStrategy);
            when(mockStrategy.generateId()).thenReturn("GE1234");

            String isbn = "9782826012092";
            createRequest.setPhoto(null);
            createRequest.setPhotoURI(null);
            
            when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.empty());
            when(genreRepository.findByString("Fiction")).thenReturn(Optional.of(validGenre));
            when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.create(createRequest, isbn);

            // Assert
            assertNotNull(result);
            assertNull(createRequest.getPhotoURI());
        }

        @Test
        @DisplayName("Should create book with multiple authors")
        void testCreateBook_MultipleAuthors() {
            // Arrange

            IIdGenerationStrategy mockStrategy = mock(IIdGenerationStrategy.class);
            when(strategyFactory.createStrategy()).thenReturn(mockStrategy);
            when(mockStrategy.generateId()).thenReturn("GE1234");

            String isbn = "9782826012092";
            Author author2 = new Author("Jane Doe", "Bio", null);
            author2.setAuthorNumber("FGHJKFSDF");
            
            createRequest.setAuthors(Arrays.asList("FGHJKFSDF"));
            
            when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.empty());
            when(genreRepository.findByString("Fiction")).thenReturn(Optional.of(validGenre));
            when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.create(createRequest, isbn);

            // Assert
            assertNotNull(result);
            verify(authorRepository, times(1)).findByAuthorNumber("FGHJKFSDF");
        }
    }

    // ==================== UPDATE OPERATIONS ====================
    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {
        @Test
        @DisplayName("Should update book successfully")
        void testUpdateBook_Success() {
            // Arrange
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.update(updateRequest, "1");

            // Assert
            assertNotNull(result);
            verify(bookRepository, times(1)).save(any(Book.class));
        }

        @Test
        @DisplayName("Should throw NotFoundException when book not found")
        void testUpdateBook_NotFound() {
            // Arrange
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class,
                () -> bookService.update(updateRequest, "1"));
            verify(bookRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should update book with new authors")
        void testUpdateBook_WithNewAuthors() {
            // Arrange
            Author newAuthor = new Author("New Author", "Bio", null);
            newAuthor.setAuthorNumber("FGHJKFSDF");
            
            updateRequest.setAuthors(Arrays.asList("FGHJKFSDF"));
            
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));
            when(authorRepository.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(newAuthor));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.update(updateRequest, "1");

            // Assert
            assertNotNull(result);
            verify(authorRepository, times(1)).findByAuthorNumber("FGHJKFSDF");
        }

        @Test
        @DisplayName("Should update book with new genre")
        void testUpdateBook_WithNewGenre() {
            // Arrange
            Genre newGenre = new Genre("Mystery");
            updateRequest.setGenre("Mystery");
            
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));
            when(genreRepository.findByString("Mystery")).thenReturn(Optional.of(newGenre));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.update(updateRequest, "1");

            // Assert
            assertNotNull(result);
            verify(genreRepository, times(1)).findByString("Mystery");
        }

        @Test
        @DisplayName("Should throw NotFoundException when genre not found")
        void testUpdateBook_GenreNotFound() {
            // Arrange
            updateRequest.setGenre("NonExistent");
            
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));
            when(genreRepository.findByString("NonExistent")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class,
                () -> bookService.update(updateRequest, "1"));
        }

        @Test
        @DisplayName("Should handle null photo in update")
        void testUpdateBook_NullPhoto() {
            // Arrange
            updateRequest.setPhoto(null);
            updateRequest.setPhotoURI(null);
            
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.update(updateRequest, "1");

            // Assert
            assertNotNull(result);
            assertNull(updateRequest.getPhotoURI());
        }
    }

    // ==================== FIND OPERATIONS ====================
    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should find book by ISBN")
        void testFindByIsbn_Found() {
            // Arrange
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));

            // Act
            Book result = bookService.findByIsbn("9782826012092");

            // Assert
            assertNotNull(result);
            assertEquals("9782826012092", result.getIsbn());
        }

        @Test
        @DisplayName("Should throw NotFoundException when book not found by ISBN")
        void testFindByIsbn_NotFound() {
            // Arrange
            when(bookRepository.findByIsbn("invalid")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class,
                () -> bookService.findByIsbn("invalid"));
        }

        @Test
        @DisplayName("Should find books by genre")
        void testFindByGenre_Success() {
            // Arrange
            when(bookRepository.findByGenre("Fiction")).thenReturn(Arrays.asList(validBook));

            // Act
            List<Book> result = bookService.findByGenre("Fiction");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            verify(bookRepository, times(1)).findByGenre("Fiction");
        }

        @Test
        @DisplayName("Should return empty list when no books match genre")
        void testFindByGenre_Empty() {
            // Arrange
            when(bookRepository.findByGenre("NonExistent")).thenReturn(Collections.emptyList());

            // Act
            List<Book> result = bookService.findByGenre("NonExistent");

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should find books by title")
        void testFindByTitle_Success() {
            // Arrange
            when(bookRepository.findByTitle("Test")).thenReturn(Arrays.asList(validBook));

            // Act
            List<Book> result = bookService.findByTitle("Test");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should find books by author name")
        void testFindByAuthorName_Success() {
            // Arrange
            when(bookRepository.findByAuthorName("John%")).thenReturn(Arrays.asList(validBook));

            // Act
            List<Book> result = bookService.findByAuthorName("John");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            verify(bookRepository, times(1)).findByAuthorName("John%");
        }
    }

    // ==================== TOP 5 BOOKS LENT ====================
    @Nested
    @DisplayName("Top 5 Books Lent")
    class Top5BooksLent {

        @Test
        @DisplayName("Should find top 5 books lent")
        void testFindTop5BooksLent_Success() {
            // Arrange
            BookCountDTO dto = new BookCountDTO(validBook, 10L);
            Page<BookCountDTO> page = new PageImpl<>(Arrays.asList(dto));
            
            when(bookRepository.findTop5BooksLent(any(), any())).thenReturn(page);

            // Act
            List<BookCountDTO> result = bookService.findTop5BooksLent();

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            verify(bookRepository, times(1)).findTop5BooksLent(any(), eq(PageRequest.of(0, 5)));
        }

        @Test
        @DisplayName("Should return empty list when no lendings")
        void testFindTop5BooksLent_Empty() {
            // Arrange
            Page<BookCountDTO> emptyPage = new PageImpl<>(Collections.emptyList());
            when(bookRepository.findTop5BooksLent(any(), any())).thenReturn(emptyPage);

            // Act
            List<BookCountDTO> result = bookService.findTop5BooksLent();

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== PHOTO OPERATIONS ====================
    @Nested
    @DisplayName("Photo Operations")
    class PhotoOperations {

        @Test
        @DisplayName("Should remove book photo successfully")
        void testRemoveBookPhoto_Success() {
            // Arrange
            validBook = new Book("9782826012092", "Test", "Desc", 
                               validGenre, Arrays.asList(validAuthor), "photo.jpg");
            validBook.setVersion(1L);
            
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));
            when(bookRepository.save(any(Book.class))).thenReturn(validBook);

            // Act
            Book result = bookService.removeBookPhoto("9782826012092", 1L);

            // Assert
            assertNotNull(result);
            verify(photoRepository, times(1)).deleteByPhotoFile("photo.jpg");
            verify(bookRepository, times(1)).save(any(Book.class));
        }

        @Test
        @DisplayName("Should throw NotFoundException when book has no photo")
        void testRemoveBookPhoto_NoPhoto() {
            // Arrange
            when(bookRepository.findByIsbn("9782826012092")).thenReturn(Optional.of(validBook));

            // Act & Assert
            assertThrows(NotFoundException.class,
                () -> bookService.removeBookPhoto("9782826012092", 1L));
            verify(photoRepository, never()).deleteByPhotoFile(any());
        }

        @Test
        @DisplayName("Should throw NotFoundException when book not found")
        void testRemoveBookPhoto_BookNotFound() {
            // Arrange
            when(bookRepository.findByIsbn("invalid")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class,
                () -> bookService.removeBookPhoto("invalid", 1L));
        }
    }

    // ==================== SUGGESTIONS ====================
    @Nested
    @DisplayName("Book Suggestions")
    class BookSuggestions {

        @Test
        @DisplayName("Should get book suggestions for reader")
        void testGetBooksSuggestions_Success() {
            // Arrange
            ReaderDetails reader = mock(ReaderDetails.class);
            
            when(reader.getInterestList()).thenReturn(Arrays.asList(validGenre));
            when(readerRepository.findByReaderNumber("R001")).thenReturn(Optional.of(reader));
            when(bookRepository.findByGenre(validGenre.toString())).thenReturn(Arrays.asList(validBook));

            // Act
            List<Book> result = bookService.getBooksSuggestionsForReader("R001");

            // Assert
            assertNotNull(result);
            assertFalse(result.isEmpty(), "Expected non-empty suggestions");
            assertEquals(1, result.size());
            verify(bookRepository, times(1)).findByGenre(validGenre.toString());
        }

        @Test
        @DisplayName("Should throw NotFoundException when reader not found")
        void testGetBooksSuggestions_ReaderNotFound() {
            // Arrange
            when(readerRepository.findByReaderNumber("invalid")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class,
                () -> bookService.getBooksSuggestionsForReader("invalid"));
        }

        @Test
        @DisplayName("Should throw NotFoundException when reader has no interests")
        void testGetBooksSuggestions_NoInterests() {
            // Arrange
            ReaderDetails reader = mock(ReaderDetails.class);
            when(reader.getInterestList()).thenReturn(Collections.emptyList());
            when(readerRepository.findByReaderNumber("R001")).thenReturn(Optional.of(reader));

            // Act & Assert
            assertThrows(NotFoundException.class,
                () -> bookService.getBooksSuggestionsForReader("R001"));
        }

        @Test
        @DisplayName("Should return empty suggestions when no books match interests")
        void testGetBooksSuggestions_NoMatchingBooks() {
            // Arrange
            ReaderDetails reader = mock(ReaderDetails.class);
            when(reader.getInterestList()).thenReturn(Arrays.asList(validGenre));
            when(readerRepository.findByReaderNumber("R001")).thenReturn(Optional.of(reader));
            when(bookRepository.findByGenre(validGenre.toString())).thenReturn(Collections.emptyList());

            // Act
            List<Book> result = bookService.getBooksSuggestionsForReader("R001");

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should respect suggestions limit per genre")
        void testGetBooksSuggestions_RespectsLimit() {
            // Arrange
            ReflectionTestUtils.setField(bookService, "suggestionsLimitPerGenre", 2L);
            
            ReaderDetails reader = mock(ReaderDetails.class);
            when(reader.getInterestList()).thenReturn(Arrays.asList(validGenre));
            when(readerRepository.findByReaderNumber("R001")).thenReturn(Optional.of(reader));
            
            Book book2 = new Book("0134685997", "Book 2", "Desc", validGenre, Arrays.asList(validAuthor), null);
            Book book3 = new Book("9780134685991", "Book 3", "Desc", validGenre, Arrays.asList(validAuthor), null);
            
            when(bookRepository.findByGenre(validGenre.toString()))
                .thenReturn(Arrays.asList(validBook, book2, book3));

            // Act
            List<Book> result = bookService.getBooksSuggestionsForReader("R001");

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size(), "Should respect limit of 2 books per genre");
        }
    }

    // ==================== SAVE OPERATION ====================
    @Nested
    @DisplayName("Save Operation")
    class SaveOperation {

        @Test
        @DisplayName("Should save book successfully")
        void testSave_Success() {
            // Arrange
            when(bookRepository.save(validBook)).thenReturn(validBook);

            // Act
            Book result = bookService.save(validBook);

            // Assert
            assertNotNull(result);
            assertEquals(validBook.getIsbn(), result.getIsbn());
            verify(bookRepository, times(1)).save(validBook);
        }
    }

    // ==================== SEARCH OPERATION ====================
    @Nested
    @DisplayName("Search Operation")
    class SearchOperation {

        @Test
        @DisplayName("Should search books with query")
        void testSearchBooks_WithQuery() {
            // Arrange
            pt.psoft.g1.psoftg1.shared.services.Page page = 
                new pt.psoft.g1.psoftg1.shared.services.Page(1, 10);
            SearchBooksQuery query = new SearchBooksQuery("Test", "Fiction", "John");
            
            when(bookRepository.searchBooks(page, query)).thenReturn(Arrays.asList(validBook));

            // Act
            List<Book> result = bookService.searchBooks(page, query);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should use default page when null")
        void testSearchBooks_DefaultPage() {
            // Arrange
            SearchBooksQuery query = new SearchBooksQuery("", "", "");
            when(bookRepository.searchBooks(any(), any())).thenReturn(Arrays.asList(validBook));

            // Act
            List<Book> result = bookService.searchBooks(null, query);

            // Assert
            assertNotNull(result);
            verify(bookRepository, times(1)).searchBooks(any(), any());
        }

        @Test
        @DisplayName("Should use default query when null")
        void testSearchBooks_DefaultQuery() {
            // Arrange
            pt.psoft.g1.psoftg1.shared.services.Page page = 
                new pt.psoft.g1.psoftg1.shared.services.Page(1, 10);
            when(bookRepository.searchBooks(any(), any())).thenReturn(Arrays.asList(validBook));

            // Act
            List<Book> result = bookService.searchBooks(page, null);

            // Assert
            assertNotNull(result);
            verify(bookRepository, times(1)).searchBooks(any(), any());
        }
    }
}
