package pt.psoft.g1.psoftg1.authormanagement.api;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.services.AuthorService;
import pt.psoft.g1.psoftg1.authormanagement.services.CreateAuthorRequest;
import pt.psoft.g1.psoftg1.authormanagement.services.UpdateAuthorRequest;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookView;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookViewMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.shared.api.ListResponse;
import pt.psoft.g1.psoftg1.shared.services.ConcurrencyService;
import pt.psoft.g1.psoftg1.shared.services.FileStorageService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthorControllerTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Mock
        private AuthorService authorService;
        @Mock private AuthorViewMapper authorViewMapper;
        @Mock private ConcurrencyService concurrencyService;
        @Mock private FileStorageService fileStorageService;
        @Mock private BookViewMapper bookViewMapper;
        @Mock private WebRequest webRequest;

        @InjectMocks
        private AuthorController controller;

        @BeforeEach
        void setup() {
            MockitoAnnotations.openMocks(this);
            ServletUriComponentsBuilder.fromUriString("http://localhost/api/authors").build();
        }

        @Test
        void create_shouldReturnCreatedResponseWithBody() {
            CreateAuthorRequest request = new CreateAuthorRequest();
            MultipartFile mockFile = mock(MultipartFile.class);
            request.setPhoto(mockFile);
            when(fileStorageService.getRequestPhoto(mockFile)).thenReturn("photo.png");

            Author mockAuthor = new Author("Robert Martin", "Clean Code author", "photo.png");
            when(authorService.create(request)).thenReturn(mockAuthor);
            when(authorViewMapper.toAuthorView(mockAuthor)).thenReturn(new AuthorView());

            // Mock request context to avoid IllegalStateException
            MockHttpServletRequest mockRequest = new MockHttpServletRequest();
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));

            ResponseEntity<AuthorView> response = controller.create(request);

            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertNotNull(response.getBody());
            verify(fileStorageService).getRequestPhoto(mockFile);
            verify(authorService).create(request);
        }

        @Test
        void partialUpdate_shouldReturnUpdatedResponse() {
            String authorNumber = "A1";
            UpdateAuthorRequest request = new UpdateAuthorRequest();
            MultipartFile file = mock(MultipartFile.class);
            request.setPhoto(file);
            when(webRequest.getHeader(ConcurrencyService.IF_MATCH)).thenReturn("1");
            when(concurrencyService.getVersionFromIfMatchHeader("1")).thenReturn(1L);
            when(fileStorageService.getRequestPhoto(file)).thenReturn("updated.png");

            Author updatedAuthor = new Author("Kent Beck", "TDD Pioneer", "updated.png");
            updatedAuthor.setVersion(2L);
            when(authorService.partialUpdate(authorNumber, request, 1L)).thenReturn(updatedAuthor);
            when(authorViewMapper.toAuthorView(updatedAuthor)).thenReturn(new AuthorView());

            ResponseEntity<AuthorView> response = controller.partialUpdate(authorNumber, webRequest, request);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("\"2\"", response.getHeaders().getETag());
        }

        @Test
        void findByAuthorNumber_shouldReturnAuthorView() {
            Author author = new Author("Robert Martin", "Clean Code", "photo.png");
            author.setAuthorNumber("A1");
            author.setVersion(1L);
            when(authorService.findByAuthorNumber("A1")).thenReturn(Optional.of(author));
            when(authorViewMapper.toAuthorView(author)).thenReturn(new AuthorView());

            ResponseEntity<AuthorView> response = controller.findByAuthorNumber("A1");

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("\"1\"", response.getHeaders().getETag());
            verify(authorService).findByAuthorNumber("A1");
        }

        @Test
        void findByName_shouldReturnListResponse() {
            Author author = new Author("Robert Martin", "Clean Code", "photo.png");
            when(authorService.findByName("Robert")).thenReturn(List.of(author));
            when(authorViewMapper.toAuthorView(List.of(author))).thenReturn(List.of(new AuthorView()));

            ListResponse<AuthorView> response = controller.findByName("Robert");

            assertEquals(1, response.getItems().size());
        }

        @Test
        void getBooksByAuthorNumber_shouldReturnBookList() {
            Author author = new Author("Kent Beck", "TDD by Example", "photo.png");
            when(authorService.findByAuthorNumber("A1")).thenReturn(Optional.of(author));

            Genre genre = new Genre("Software");
            Book book = new Book("9780306406157", "TDD", "desc", genre, List.of(author), "photo");
            when(authorService.findBooksByAuthorNumber("A1")).thenReturn(List.of(book));
            when(bookViewMapper.toBookView(List.of(book))).thenReturn(List.of(new BookView()));

            ListResponse<BookView> response = controller.getBooksByAuthorNumber("A1");

            assertEquals(1, response.getItems().size());
        }

        @Test
        void getTop5_shouldReturnListOfAuthors() {
            AuthorLendingView view = new AuthorLendingView("Robert Martin", 10L);
            when(authorService.findTopAuthorByLendings()).thenReturn(List.of(view));

            ListResponse<AuthorLendingView> result = controller.getTop5();

            assertEquals(1, result.getItems().size());
            assertEquals("Robert Martin", result.getItems().get(0).getAuthorName());
        }

        @Test
        void getSpecificAuthorPhoto_shouldReturnImageBytes() {
            Author author = new Author("Robert Martin", "Clean Code", "photo.png");
            author.setAuthorNumber("A1");
            when(authorService.findByAuthorNumber("A1")).thenReturn(Optional.of(author));
            when(fileStorageService.getFile("photo.png")).thenReturn(new byte[]{1, 2, 3});
            when(fileStorageService.getExtension("photo.png")).thenReturn(Optional.of("png"));

            ResponseEntity<byte[]> response = controller.getSpecificAuthorPhoto("A1");

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
        }

        @Test
        void deleteBookPhoto_shouldDeleteAndReturnOk() {
            Author author = new Author("Robert Martin", "Clean Code", "photo.png");
            author.setAuthorNumber("A1");
            author.setVersion(1L);
            when(authorService.findByAuthorNumber("A1")).thenReturn(Optional.of(author));

            ResponseEntity<Void> response = controller.deleteBookPhoto("A1");

            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(fileStorageService).deleteFile("photo.png");
            verify(authorService).removeAuthorPhoto("A1", 1L);
        }

        @Test
        void getAuthorWithCoAuthors_shouldReturnMappedView() {
            Author mainAuthor = new Author("Martin Fowler", "Refactoring Guru", "photo.png");
            mainAuthor.setAuthorNumber("A1");
            Author coAuthor = new Author("Kent Beck", "XP Expert", "photo2.png");
            coAuthor.setAuthorNumber("A2");

            when(authorService.findByAuthorNumber("A1")).thenReturn(Optional.of(mainAuthor));
            when(authorService.findCoAuthorsByAuthorNumber("A1")).thenReturn(List.of(coAuthor));
            when(authorService.findBooksByAuthorNumber("A2")).thenReturn(List.of());

            CoAuthorView coAuthorView = new CoAuthorView("Kent Beck", Map.of(), List.of());
            when(authorViewMapper.toCoAuthorView(eq(coAuthor), anyList())).thenReturn(coAuthorView);

            AuthorCoAuthorBooksView finalView =
                    new AuthorCoAuthorBooksView(new AuthorView(), List.of(coAuthorView));
            when(authorViewMapper.toAuthorCoAuthorBooksView(eq(mainAuthor), anyList())).thenReturn(finalView);

            AuthorCoAuthorBooksView result = controller.getAuthorWithCoAuthors("A1");

            assertNotNull(result);
            verify(authorService).findCoAuthorsByAuthorNumber("A1");
        }
    }
}