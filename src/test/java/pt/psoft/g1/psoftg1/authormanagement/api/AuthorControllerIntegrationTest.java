package pt.psoft.g1.psoftg1.authormanagement.api;

//import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.services.AuthorService;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookViewMapper;
import pt.psoft.g1.psoftg1.shared.services.ConcurrencyService;
import pt.psoft.g1.psoftg1.shared.services.FileStorageService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Based on https://www.baeldung.com/spring-boot-testing
 * <p>Adaptations to Junit 5 with ChatGPT
 */
@ExtendWith(SpringExtension.class)
@WebMvcTest(AuthorController.class)
@AutoConfigureMockMvc
public class AuthorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    //@Autowired
    //private ObjectMapper objectMapper;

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

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /*
    @Test
    @WithMockUser
    public void whenGetAuthorById_thenReturnAuthor() throws Exception {
        Author author = new Author("Alex", "Biography", null);
        author.setAuthorNumber("FGHJKFSDF");
        
        AuthorView authorView = new AuthorView();
        authorView.setAuthorNumber("FGHJKFSDF");
        authorView.setName("Alex");
        authorView.setBio("Biography");

        given(authorService.findByAuthorNumber("FGHJKFSDF")).willReturn(Optional.of(author));
        given(authorViewMapper.toAuthorView(any(Author.class))).willReturn(authorView);

        mockMvc.perform(get("/api/authors/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alex"))
                .andExpect(jsonPath("$.authorNumber").value(1));
    }

    @Test
    @WithMockUser
    public void whenSearchByName_thenReturnAuthors() throws Exception {
        Author author = new Author("Alex", "Biography", null);
        List<Author> authors = Arrays.asList(author);
        
        AuthorView authorView = new AuthorView();
        authorView.setName("Alex");
        
        given(authorService.findByName("Alex")).willReturn(authors);
        given(authorViewMapper.toAuthorView(authors)).willReturn(Arrays.asList(authorView));

        mockMvc.perform(get("/api/authors?name=Alex")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].name").value("Alex"));
    }

    */
}
