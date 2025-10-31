package pt.psoft.g1.psoftg1.bookmanagement.api;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.services.*;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnService;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.lendingmanagement.services.LendingService;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderNumber;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderService;
import pt.psoft.g1.psoftg1.shared.api.ListResponse;
import pt.psoft.g1.psoftg1.shared.model.Photo;
import pt.psoft.g1.psoftg1.shared.services.ConcurrencyService;
import pt.psoft.g1.psoftg1.shared.services.FileStorageService;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.shared.services.SearchRequest;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.services.UserService;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link BookController}.
 * <p>
 * These tests verify the correctness and robustness of the ISBN-related endpoint,
 * ensuring proper response handling, delegation, and exception management.
 * </p>
 *
 * <p>Tests are organized into:</p>
 * <ul>
 *     <li><b>Opaque-box tests:</b> Validate external behavior based on inputs and expected outputs.</li>
 *     <li><b>Transparent-box tests:</b> Inspect internal interactions and control flow.</li>
 * </ul>
 *
 * <p>All tests follow the <b>Arrange–Act–Assert (AAA)</b> pattern.</p>
 */
class BookControllerTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that when a valid ISBN is returned from the service,
         * the controller responds with {@code 200 OK} and the expected {@link IsbnDTO}.
         */
        @Test
        void shouldReturnOkWhenValidIsbnFound() {
            // Arrange
            IIsbnService mockIsbnService = mock(IIsbnService.class);
            IsbnDTO dto = new IsbnDTO();
            dto.setIsbn("9783161484100");
            when(mockIsbnService.getIsbnByTitle("Clean Code")).thenReturn(dto);

            BookController controller = new BookController(
                    mock(BookService.class),
                    mock(LendingService.class),
                    mock(ConcurrencyService.class),
                    mock(FileStorageService.class),
                    mock(UserService.class),
                    mock(ReaderService.class),
                    mock(BookViewMapper.class),
                    mockIsbnService
            );

            // Act
            ResponseEntity<IsbnDTO> response = controller.getIsbnByTitle("Clean Code");

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode(), "Expected 200 OK when ISBN is found");
            assertNotNull(response.getBody(), "Response body should not be null");
            assertEquals("9783161484100", response.getBody().getIsbn(), "Returned ISBN should match expected value");
        }

        /**
         * Ensures that when the service returns {@code null} or an empty ISBN,
         * the controller responds with {@code 404 Not Found}.
         */
        @Test
        void shouldReturnNotFoundWhenIsbnNotFound() {
            // Arrange
            IIsbnService mockIsbnService = mock(IIsbnService.class);
            when(mockIsbnService.getIsbnByTitle("Unknown Book")).thenReturn(null);

            BookController controller = new BookController(
                    mock(BookService.class),
                    mock(LendingService.class),
                    mock(ConcurrencyService.class),
                    mock(FileStorageService.class),
                    mock(UserService.class),
                    mock(ReaderService.class),
                    mock(BookViewMapper.class),
                    mockIsbnService
            );

            // Act
            ResponseEntity<IsbnDTO> response = controller.getIsbnByTitle("Unknown Book");

            // Assert
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), "Expected 404 NOT FOUND when no ISBN is available");
        }

        /**
         * Ensures that when the service throws an exception,
         * the controller wraps it in a {@link ResponseStatusException} with {@code 400 Bad Request}.
         */
        @Test
        void shouldThrowBadRequestWhenServiceFails() {
            // Arrange
            IIsbnService mockIsbnService = mock(IIsbnService.class);
            when(mockIsbnService.getIsbnByTitle("BadInput")).thenThrow(new RuntimeException("Invalid title"));

            BookController controller = new BookController(
                    mock(BookService.class),
                    mock(LendingService.class),
                    mock(ConcurrencyService.class),
                    mock(FileStorageService.class),
                    mock(UserService.class),
                    mock(ReaderService.class),
                    mock(BookViewMapper.class),
                    mockIsbnService
            );

            // Act & Assert
            ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                    () -> controller.getIsbnByTitle("BadInput"),
                    "Expected a ResponseStatusException when service throws");

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode(), "Expected 400 BAD REQUEST for service failure");
            assertTrue(exception.getReason().contains("Failed to fetch ISBN"), "Exception reason should mention failure");
        }


        // region Helpers
        private BookController createControllerWithMocks(IIsbnService isbnService, BookService bookService, LendingService lendingService, FileStorageService fileStorageService, ReaderService readerService, UserService userService) {
            return new BookController(
                    bookService != null ? bookService : mock(BookService.class),
                    lendingService != null ? lendingService : mock(LendingService.class),
                    mock(ConcurrencyService.class),
                    fileStorageService != null ? fileStorageService : mock(FileStorageService.class),
                    userService != null ? userService : mock(UserService.class),
                    readerService != null ? readerService : mock(ReaderService.class),
                    mock(BookViewMapper.class),
                    isbnService != null ? isbnService : mock(IIsbnService.class)
            );
        }

        private Book sampleBook() {
            Genre validGenre = new Genre("Fiction");
            Author author1 = new Author("John Doe", "Biography of John", null);
            author1.setAuthorNumber("FGHJKFSDF");
            List <Author> validAuthors = Arrays.asList(author1);
            String validIsbn = "9782826012092";
            String validTitle = "Test Book";
            String validDescription = "A compelling story";

            Book book = new Book(validIsbn, validTitle, validDescription,
                    validGenre, validAuthors, "photo.jpg");
            return book;
        }

        @Test
        void shouldReturnBadRequestWhenServiceThrowsException() {
            // Arrange
            BookService bookService = mock(BookService.class);
            when(bookService.create(any(), anyString())).thenThrow(new RuntimeException("error"));
            BookController controller = createControllerWithMocks(null, bookService, null, mock(FileStorageService.class), null, null);

            // Act
            ResponseEntity<BookView> response = controller.create(new CreateBookRequest(), "ISBN");

            // Assert
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }

        @Test
        void shouldReturnBookWhenFound() {
            // Arrange
            BookService bookService = mock(BookService.class);
            BookViewMapper mapper = mock(BookViewMapper.class);

            Book book = sampleBook();
            book.setVersion(1L);

            when(bookService.findByIsbn("123")).thenReturn(book);
            when(mapper.toBookView(book)).thenReturn(new BookView());

            BookController controller = new BookController(bookService, mock(LendingService.class), mock(ConcurrencyService.class),
                    mock(FileStorageService.class), mock(UserService.class), mock(ReaderService.class), mapper, mock(IIsbnService.class));

            // Act
            ResponseEntity<BookView> response = controller.findByIsbn("123");

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }

        @Test
        void shouldReturnNotFoundWhenBookHasNoPhoto() {
            // Arrange
            BookService bookService = mock(BookService.class);
            Book book = sampleBook();
            book.setPhoto(null);
            when(bookService.findByIsbn("123")).thenReturn(book);

            BookController controller = createControllerWithMocks(null, bookService, null, mock(FileStorageService.class), null, null);

            // Act
            ResponseEntity<Void> response = controller.deleteBookPhoto("123");

            // Assert
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }

        @Test
        void shouldReturnImageWhenPhotoExists() {
            // Arrange
            BookService bookService = mock(BookService.class);
            FileStorageService fileStorage = mock(FileStorageService.class);
            Book book = sampleBook();
            when(bookService.findByIsbn("123")).thenReturn(book);
            when(fileStorage.getFile(anyString())).thenReturn("bytes".getBytes());
            when(fileStorage.getExtension(anyString())).thenReturn(Optional.of("png"));

            BookController controller = createControllerWithMocks(null, bookService, null, fileStorage, null, null);

            // Act
            ResponseEntity<byte[]> response = controller.getSpecificBookPhoto("123");

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
            assertNotNull(response.getBody());
        }

        @Test
        void shouldReturnOkWhenBookHasNoPhoto() {
            // Arrange
            BookService bookService = mock(BookService.class);
            Book book = sampleBook();
            book.setPhoto(null);
            when(bookService.findByIsbn("123")).thenReturn(book);
            BookController controller = createControllerWithMocks(null, bookService, null, mock(FileStorageService.class), null, null);

            // Act
            ResponseEntity<byte[]> response = controller.getSpecificBookPhoto("123");

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNull(response.getBody());
        }

        @Test
        void shouldThrowValidationExceptionWhenExtensionMissing() {
            // Arrange
            BookService bookService = mock(BookService.class);
            FileStorageService fileStorage = mock(FileStorageService.class);
            Book book = sampleBook();
            when(bookService.findByIsbn("123")).thenReturn(book);
            when(fileStorage.getExtension(anyString())).thenReturn(Optional.empty());
            when(fileStorage.getFile(anyString())).thenReturn("abc".getBytes());

            BookController controller = createControllerWithMocks(null, bookService, null, fileStorage, null, null);

            // Act & Assert
            assertThrows(ValidationException.class, () -> controller.getSpecificBookPhoto("123"));
        }

        @Test
        void shouldReturnBooksWhenFound() {
            // Arrange
            BookService bookService = mock(BookService.class);
            when(bookService.findByTitle("Clean")).thenReturn(List.of(sampleBook()));
            BookViewMapper mapper = mock(BookViewMapper.class);
            when(mapper.toBookView(anyList())).thenReturn(List.of(new BookView()));
            BookController controller = new BookController(bookService, mock(LendingService.class), mock(ConcurrencyService.class),
                    mock(FileStorageService.class), mock(UserService.class), mock(ReaderService.class), mapper, mock(IIsbnService.class));

            // Act
            ListResponse<BookView> response = controller.findBooks("Clean", null, null);

            // Assert
            assertFalse(response.getItems().isEmpty());
        }

        @Test
        void shouldThrowNotFoundWhenNoBooksFound() {
            // Arrange
            BookService bookService = mock(BookService.class);
            when(bookService.findByTitle("None")).thenReturn(Collections.emptyList());
            BookController controller = createControllerWithMocks(null, bookService, null, null, null, null);

            // Act & Assert
            assertThrows(NotFoundException.class, () -> controller.findBooks("None", null, null));
        }

        @Test
        void shouldReturnBookSuggestionsForReader() {
            // Arrange
            UserService userService = mock(UserService.class);
            ReaderService readerService = mock(ReaderService.class);
            BookService bookService = mock(BookService.class);
            BookViewMapper mapper = mock(BookViewMapper.class);

            when(userService.getAuthenticatedUser(any())).thenReturn(new User("john", "passWORD!123"));
            ReaderDetails details = mock(ReaderDetails.class);
            when(details.getReaderNumber()).thenReturn(String.valueOf(new ReaderNumber(123455)));
            when(readerService.findByUsername("john")).thenReturn(Optional.of(details));
            when(bookService.getBooksSuggestionsForReader("R001")).thenReturn(List.of(sampleBook()));
            when(mapper.toBookView(anyList())).thenReturn(List.of(new BookView()));

            BookController controller = new BookController(
                    bookService,
                    mock(LendingService.class),
                    mock(ConcurrencyService.class),
                    mock(FileStorageService.class),
                    userService,
                    readerService,
                    mapper,
                    mock(IIsbnService.class)
            );

            // Act
            ListResponse<BookView> response = controller.getBooksSuggestions(null);

            // Assert
            assertFalse(response.getItems().isEmpty());
        }

        @Test
        void shouldReturnOkForValidTitle() {
            IIsbnService service = mock(IIsbnService.class);
            IsbnDTO dto = new IsbnDTO();
            dto.setIsbn("9780000");
            when(service.getIsbnByTitle("Clean Code")).thenReturn(dto);

            BookController controller = createControllerWithMocks(service, null, null, null, null, null);

            ResponseEntity<IsbnDTO> response = controller.getIsbnByTitle("Clean Code");
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        void shouldReturnNotFoundForUnknownTitle() {
            IIsbnService service = mock(IIsbnService.class);
            when(service.getIsbnByTitle("Unknown")).thenReturn(null);
            BookController controller = createControllerWithMocks(service, null, null, null, null, null);

            ResponseEntity<IsbnDTO> response = controller.getIsbnByTitle("Unknown");
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }

    }
}