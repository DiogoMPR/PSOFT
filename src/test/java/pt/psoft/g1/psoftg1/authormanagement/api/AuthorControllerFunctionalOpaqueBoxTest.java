package pt.psoft.g1.psoftg1.authormanagement.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.services.AuthorService;
import pt.psoft.g1.psoftg1.authormanagement.services.CreateAuthorRequest;
import pt.psoft.g1.psoftg1.authormanagement.services.UpdateAuthorRequest;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookViewMapper;
import pt.psoft.g1.psoftg1.shared.services.ConcurrencyService;
import pt.psoft.g1.psoftg1.shared.services.FileStorageService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthorController.class)
@DisplayName("Functional Opaque-Box Tests for AuthorController")
class AuthorControllerFunctionalOpaqueBoxTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthorService authorService;

    @MockBean
    private AuthorViewMapper authorViewMapper;

    @MockBean
    private ConcurrencyService concurrencyService;

    @MockBean
    private FileStorageService fileStorageService;

    @MockBean
    private BookViewMapper bookViewMapper;

    private Author validAuthor;
    private AuthorView authorView;


    @BeforeEach
    void setUp() {
        validAuthor = new Author("John Doe", "Biography", null);
        validAuthor.setAuthorNumber("FGHJKFSDF");
        validAuthor.setVersion(1L);

        authorView = new AuthorView();
        authorView.setAuthorNumber("FGHJKFSDF");
        authorView.setName("John Doe");
        authorView.setBio("Biography");
    }


    /*
    @Test
    @WithMockUser
    @DisplayName("POST /api/authors - Should create author successfully")
    void testCreateAuthor_Success() throws Exception {
        // Arrange
        CreateAuthorRequest request = new CreateAuthorRequest();
        request.setName("John Doe");
        request.setBio("Biography");

        when(fileStorageService.getRequestPhoto(any())).thenReturn(null);
        when(authorService.create(any(CreateAuthorRequest.class))).thenReturn(validAuthor);
        when(authorViewMapper.toAuthorView(any(Author.class))).thenReturn(authorView);

        // Act & Assert
        mockMvc.perform(post("/api/authors")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(header().exists("ETag"))
                .andExpect(jsonPath("$.authorNumber").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/authors/{authorNumber} - Should return author when found")
    void testFindByAuthorNumber_Success() throws Exception {
        // Arrange
        when(authorService.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
        when(authorViewMapper.toAuthorView(any(Author.class))).thenReturn(authorView);

        // Act & Assert
        mockMvc.perform(get("/api/authors/1"))
                .andExpect(status().isOk())
                .andExpect(header().exists("ETag"))
                .andExpect(jsonPath("$.authorNumber").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/authors/{authorNumber} - Should return 404 when not found")
    void testFindByAuthorNumber_NotFound() throws Exception {
        // Arrange
        when(authorService.findByAuthorNumber("FGHJKFSDF"))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/authors/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/authors?name=John - Should search authors by name")
    void testFindByName_Success() throws Exception {
        // Arrange
        List<Author> authors = Arrays.asList(validAuthor);
        List<AuthorView> authorViews = Arrays.asList(authorView);
        
        when(authorService.findByName("John")).thenReturn(authors);
        when(authorViewMapper.toAuthorView(authors)).thenReturn(authorViews);

        // Act & Assert
        mockMvc.perform(get("/api/authors").param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].authorNumber").value(1))
                .andExpect(jsonPath("$.items[0].name").value("John Doe"));
    }

    @Test
    @WithMockUser
    @DisplayName("PATCH /api/authors/{authorNumber} - Should update author")
    void testPartialUpdate_Success() throws Exception {
        // Arrange
        UpdateAuthorRequest updateRequest = new UpdateAuthorRequest();
        updateRequest.setName("Updated Name");

        when(concurrencyService.getVersionFromIfMatchHeader("1")).thenReturn(1L);
        when(fileStorageService.getRequestPhoto(any())).thenReturn(null);
        when(authorService.partialUpdate(eq("FGHJKFSDF"), any(UpdateAuthorRequest.class), eq(1L)))
                .thenReturn(validAuthor);
        when(authorViewMapper.toAuthorView(any(Author.class))).thenReturn(authorView);

        // Act & Assert
        mockMvc.perform(patch("/api/authors/1")
                .with(csrf())
                .header("If-Match", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(header().exists("ETag"));
    }

    @Test
    @WithMockUser
    @DisplayName("PATCH /api/authors/{authorNumber} - Should return 400 without If-Match")
    void testPartialUpdate_MissingIfMatch() throws Exception {
        // Arrange
        UpdateAuthorRequest updateRequest = new UpdateAuthorRequest();
        updateRequest.setName("Updated Name");

        // Act & Assert
        mockMvc.perform(patch("/api/authors/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /api/authors/{authorNumber}/photo - Should delete photo")
    void testDeleteAuthorPhoto_Success() throws Exception {
        // Arrange
        validAuthor.setPhoto("photo.jpg");
        when(authorService.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
        when(authorService.removeAuthorPhoto("FGHJKFSDF", 1L)).thenReturn(Optional.of(validAuthor));

        // Act & Assert
        mockMvc.perform(delete("/api/authors/1/photo")
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/authors/{authorNumber}/coauthors - Should return co-authors")
    void testGetAuthorWithCoAuthors_Success() throws Exception {
        // Arrange
        Author coAuthor = new Author("Jane Doe", "Bio", null);
        when(authorService.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(validAuthor));
        when(authorService.findCoAuthorsByAuthorNumber("FGHJKFSDF")).thenReturn(Arrays.asList(coAuthor));
        when(authorService.findBooksByAuthorNumber(any())).thenReturn(Arrays.asList());

        AuthorCoAuthorBooksView view = new AuthorCoAuthorBooksView(authorView, Arrays.asList());
        when(authorViewMapper.toAuthorCoAuthorBooksView(any(), any())).thenReturn(view);

        // Act & Assert
        mockMvc.perform(get("/api/authors/1/coauthors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").exists())
                .andExpect(jsonPath("$.coauthors").isArray());
    }

     */

}
