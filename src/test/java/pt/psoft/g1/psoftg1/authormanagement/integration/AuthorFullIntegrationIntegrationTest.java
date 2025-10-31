/*
 * Testes de integração completos (Controller + Service + Repository).
 *
 * Estes testes utilizam uma BD H2 em memória, verificando que todas as camadas
 * (Controller, Service, Repository) funcionam em conjunto, sem mocks.
 * O objetivo é garantir que as operações CRUD e de pesquisa funcionam de ponta a ponta.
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
