package pt.psoft.g1.psoftg1.bookmanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookService;
import pt.psoft.g1.psoftg1.external.service.isbn.IIsbnService;
import pt.psoft.g1.psoftg1.lendingmanagement.services.LendingService;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderService;
import pt.psoft.g1.psoftg1.shared.services.ConcurrencyService;
import pt.psoft.g1.psoftg1.shared.services.FileStorageService;
import pt.psoft.g1.psoftg1.usermanagement.services.UserService;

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
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that the controller calls {@link IIsbnService#getIsbnByTitle(String)} exactly once
         * with the correct title.
         */
        @Test
        void shouldInvokeServiceOnceWithCorrectArgument() {
            // Arrange
            IIsbnService mockIsbnService = mock(IIsbnService.class);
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
            controller.getIsbnByTitle("Design Patterns");

            // Assert
            verify(mockIsbnService, times(1)).getIsbnByTitle("Design Patterns");
        }

        /**
         * Ensures that the injected {@link IIsbnService} instance is the same
         * as the one internally referenced by the controller.
         */
        @Test
        void shouldUseSameInjectedServiceInstance() throws Exception {
            // Arrange
            IIsbnService mockIsbnService = mock(IIsbnService.class);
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
            var field = BookController.class.getDeclaredField("isbnService");
            field.setAccessible(true);
            Object injectedService = field.get(controller);

            // Assert
            assertSame(mockIsbnService, injectedService, "Expected same instance of IIsbnService to be injected and used internally");
        }
    }
}