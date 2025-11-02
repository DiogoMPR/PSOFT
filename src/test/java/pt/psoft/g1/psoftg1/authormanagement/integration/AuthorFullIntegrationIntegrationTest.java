/**
 * Integration test suite for the Author management API that exercises end-to-end flows
 * using MockMvc and the real persistence layer.
 *
 * <p>Purpose:
 * <ul>
 *   <li>Validate HTTP endpoints for creating, listing, updating and retrieving authors.</li>
 *   <li>Assert correct HTTP status codes and response payloads returned by the controller layer.</li>
 *   <li>Verify actual persistence by reading directly from the AuthorRepository after controller operations.</li>
 *   <li>Exercise optimistic concurrency behavior using ETag / If-Match semantics on PATCH updates.</li>
 * </ul>
 *
 * <p>Test characteristics:
 * <ul>
 *   <li>Annotated with @SpringBootTest and @AutoConfigureMockMvc to run with a full application context and MockMvc.</li>
 *   <li>Transactional: each test runs inside a transaction that is rolled back at the end to keep tests isolated.</li>
 *   <li>Imports a test security configuration to provide predictable authentication/authorization for requests.</li>
 *   <li>Uses ObjectMapper for JSON (de)serialization and AuthorRepository to assert persisted state.</li>
 * </ul>
 *
 * <p>Included test scenarios (method-level intent):
 * <ul>
 *   <li>{@code shouldCreateAndRetrieveAuthorFromDatabase()} — 
 *       Sends a multipart POST to create an author, expects HTTP 201 Created, deserializes the returned AuthorView,
 *       and verifies the author is persisted in the repository with the expected name.</li>
 *
 *   <li>{@code shouldListAuthorsFromDatabase()} — 
 *       Creates two authors via multipart POST, then issues a GET /api/authors with a name filter
 *       and asserts the JSON response contains the expected author name.</li>
 *
 *   <li>{@code shouldUpdateAuthorBioWithPatch()} — 
 *       Creates an author, captures the ETag from the creation response, sends a PATCH request with
 *       Content-Type application/x-www-form-urlencoded and an If-Match header to update the bio,
 *       and finally verifies the repository reflects the updated bio (tests conditional update behavior).</li>
 *
 *   <li>{@code shouldGetAuthorDetailsByNumber()} — 
 *       Creates an author and retrieves it by its author number via GET /api/authors/{number},
 *       asserting the returned AuthorView contains the expected name and bio.</li>
 * </ul>
 *
 * <p>Best practices & notes:
 * <ul>
 *   <li>Using repository assertions in addition to controller response checks strengthens confidence that the
 *       full stack (controller → service → repository) is functioning as expected.</li>
 *   <li>Preserving transactional isolation ensures repeatable tests without external cleanup.</li>
 *   <li>ETag handling demonstrates how to test concurrency-safe update endpoints.</li>
 * </ul>
 */
package pt.psoft.g1.psoftg1.authormanagement.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.TestSecurityConfig;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorView;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestSecurityConfig.class)
class AuthorFullIntegrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndRetrieveAuthorFromDatabase() throws Exception {
        // when: criar autor
        MvcResult result = mockMvc.perform(
                multipart("/api/authors")
                    .param("name", "Tolkien")
                    .param("bio", "Fantasy")
            )
            .andExpect(status().isCreated())
            .andReturn();

        AuthorView response = objectMapper.readValue(result.getResponse().getContentAsString(), AuthorView.class);
        assertEquals("Tolkien", response.getName());

        // then: confirmar persistência real
        Author dbAuthor = authorRepository.findByAuthorNumber(response.getAuthorNumber()).orElseThrow();
        assertEquals("Tolkien", dbAuthor.getName());
    }

    @Test
    void shouldListAuthorsFromDatabase() throws Exception {
        mockMvc.perform(
            multipart("/api/authors")
                .param("name", "Tolkien")
                .param("bio", "Fantasy")
        ).andExpect(status().isCreated());

        mockMvc.perform(
            multipart("/api/authors")
                .param("name", "Lewis")
                .param("bio", "Fantasy")
        ).andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(get("/api/authors")
                .param("name", "Tolkien"))
            .andExpect(status().isOk())
            .andReturn();

        String json = result.getResponse().getContentAsString();
        assertTrue(json.contains("Tolkien"));
    }

    @Test
    void shouldUpdateAuthorBioWithPatch() throws Exception {
        // Criar autor
        MvcResult result = mockMvc.perform(
                multipart("/api/authors")
                    .param("name", "Asimov")
                    .param("bio", "Sci-fi")
            )
            .andExpect(status().isCreated())
            .andReturn();

        AuthorView created = objectMapper.readValue(result.getResponse().getContentAsString(), AuthorView.class);

        // Obter o ETag do header (remove as aspas)
        String etag = result.getResponse().getHeader("ETag").replace("\"", "");

        // Fazer PATCH para atualizar bio
        String patchBody = "bio=Science Fiction";
        mockMvc.perform(
                patch("/api/authors/" + created.getAuthorNumber())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .header("If-Match", etag)
                    .content(patchBody)
            )
            .andExpect(status().isOk());

        // Confirmar atualização na BD
        Author updated = authorRepository.findByAuthorNumber(created.getAuthorNumber()).orElseThrow();
        assertEquals("Science Fiction", updated.getBio());
    }

    @Test
    void shouldGetAuthorDetailsByNumber() throws Exception {
        // Criar autor
        MvcResult result = mockMvc.perform(
                multipart("/api/authors")
                    .param("name", "Rowling")
                    .param("bio", "Fantasy")
            )
            .andExpect(status().isCreated())
            .andReturn();

        AuthorView created = objectMapper.readValue(result.getResponse().getContentAsString(), AuthorView.class);

        // Obter detalhes pelo número
        MvcResult getResult = mockMvc.perform(get("/api/authors/" + created.getAuthorNumber()))
            .andExpect(status().isOk())
            .andReturn();

        AuthorView fetched = objectMapper.readValue(getResult.getResponse().getContentAsString(), AuthorView.class);
        assertEquals("Rowling", fetched.getName());
        assertEquals("Fantasy", fetched.getBio());
    }
}
