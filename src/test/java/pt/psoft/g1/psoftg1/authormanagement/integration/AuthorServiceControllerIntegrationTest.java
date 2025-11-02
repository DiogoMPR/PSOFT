/**
 * Integration tests for the Author REST controller and service layer behavior.
 *
 * <p>This test class boots the full Spring context (@SpringBootTest) while configuring
 * MockMvc for HTTP request simulation (@AutoConfigureMockMvc). Security for the tests
 * is provided by importing a test security configuration (@Import(TestSecurityConfig.class)).
 *
 * <p>Context collaborators:
 * - MockMvc (injected) is used to perform HTTP requests against controller endpoints.
 * - AuthorRepository is mocked (@MockBean) to isolate controller + service behavior from the
 *   persistence layer. Mockito stubs and verifications are used to control and assert
 *   repository interactions.
 * - ObjectMapper (injected) is used to deserialize JSON responses into view/DTO objects.
 *
 * <p>Test cases:
 * - shouldCreateAuthorThroughControllerAndService
 *   Simulates a multipart/form-data POST to /api/authors with required parameters.
 *   The repository save operation is stubbed to return a pre-built Author instance.
 *   Asserts that the response status is 201 Created, the returned payload contains the
 *   expected author name, and that repository.save(...) is invoked once.
 *
 * - shouldReturnBadRequestWhenNameIsMissing
 *   Sends a multipart POST to /api/authors without the required "name" parameter.
 *   Asserts that the controller responds with HTTP 400 Bad Request (validation failure).
 *
 * - shouldFindAuthorByAuthorNumber
 *   Stubs repository.findByAuthorNumber(...) to return an Optional containing an Author.
 *   Performs GET /api/authors/{authorNumber} and asserts HTTP 200 OK and that the
 *   returned AuthorView contains the expected name and authorNumber. Verifies a single
 *   repository lookup by author number.
 *
 * - shouldReturnNotFoundWhenAuthorDoesNotExist
 *   Stubs repository.findByAuthorNumber(...) to return Optional.empty().
 *   Performs GET /api/authors/{authorNumber} and asserts HTTP 404 Not Found.
 *
 * - shouldFindAuthorsByName
 *   Stubs repository.searchByNameNameStartsWith(...) to return a list of Author entities.
 *   Performs GET /api/authors?name={name} and asserts HTTP 200 OK. The JSON response is
 *   parsed into a Map to verify the presence of an "items" collection with the expected
 *   number of entries. Verifies that the search repository method is invoked once.
 *
 * <p>Notes:
 * - Tests focus on controller+service contract and input/output behavior rather than
 *   persistence details; repository interactions are verified via Mockito.
 * - Multipart requests are used to emulate form submissions (file upload endpoints).
 * - The test suite assumes Author -> AuthorView mapping handled by application code.
 */
package pt.psoft.g1.psoftg1.authormanagement.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorView;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.context.annotation.Import;
import pt.psoft.g1.psoftg1.TestSecurityConfig;

import java.util.List;
import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
class AuthorServiceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthorRepository authorRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAuthorThroughControllerAndService() throws Exception {
        // given
        Author mockAuthor = new Author("Tolkien", "Fantasy", null);
        mockAuthor.setAuthorNumber("A1");
        mockAuthor.setVersion(1L);
        Mockito.when(authorRepository.save(Mockito.any())).thenReturn(mockAuthor);

        // when
        MvcResult result = mockMvc.perform(
                multipart("/api/authors")
                    .param("name", "Tolkien")
                    .param("bio", "Fantasy")
                    .param("photoURI", "")
            )
            .andExpect(status().isCreated())
            .andReturn();

        // then
        AuthorView response = objectMapper.readValue(result.getResponse().getContentAsString(), AuthorView.class);
        assertEquals("Tolkien", response.getName());
        Mockito.verify(authorRepository, Mockito.times(1)).save(Mockito.any());
    }

    @Test
    void shouldReturnBadRequestWhenNameIsMissing() throws Exception {
        // when
        mockMvc.perform(
                multipart("/api/authors")
                    .param("bio", "Fantasy")
                    .param("photoURI", "")
            )
            .andExpect(status().isBadRequest());
        // then: não precisa de mais asserts, o objetivo é garantir o 400
    }

    @Test
    void shouldFindAuthorByAuthorNumber() throws Exception {
        // given
        Author mockAuthor = new Author("Tolkien", "Fantasy", null);
        mockAuthor.setAuthorNumber("A1");
        mockAuthor.setVersion(1L);
        Mockito.when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(mockAuthor));

        // when
        MvcResult result = mockMvc.perform(
                get("/api/authors/A1")
            )
            .andExpect(status().isOk())
            .andReturn();

        // then
        AuthorView response = objectMapper.readValue(result.getResponse().getContentAsString(), AuthorView.class);
        assertEquals("Tolkien", response.getName());
        assertEquals("A1", response.getAuthorNumber());
        Mockito.verify(authorRepository, Mockito.times(1)).findByAuthorNumber("A1");
    }

    @Test
    void shouldReturnNotFoundWhenAuthorDoesNotExist() throws Exception {
        // given
        Mockito.when(authorRepository.findByAuthorNumber("A2")).thenReturn(Optional.empty());

        // when/then
        mockMvc.perform(get("/api/authors/A2"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindAuthorsByName() throws Exception {
        // given
        Author author1 = new Author("Tolkien", "Fantasy", null);
        author1.setAuthorNumber("A1");
        author1.setVersion(1L);
        Author author2 = new Author("Tolkien Junior", "Fantasy", null);
        author2.setAuthorNumber("A2");
        author2.setVersion(1L);
        Mockito.when(authorRepository.searchByNameNameStartsWith("Tolkien"))
                .thenReturn(List.of(author1, author2));

        // when
        MvcResult result = mockMvc.perform(
                get("/api/authors")
                    .param("name", "Tolkien")
            )
            .andExpect(status().isOk())
            .andReturn();

        // then
        // parse response into a Map since ListResponse type may not be available here
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> response = objectMapper.readValue(result.getResponse().getContentAsString(), java.util.Map.class);
        assertNotNull(response.get("items"));
        @SuppressWarnings("unchecked")
        java.util.List<Object> items = (java.util.List<Object>) response.get("items");
        assertEquals(2, items.size());
        Mockito.verify(authorRepository, Mockito.times(1)).searchByNameNameStartsWith("Tolkien");
    }
}

