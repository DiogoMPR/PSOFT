/*
 * Testes de integração completos (Controller + Service + Repository).
 *
 * Estes testes utilizam uma BD H2 em memória, verificando que todas as camadas
 * (Controller, Service, Repository) funcionam em conjunto, sem mocks.
 * O objetivo é garantir que as operações CRUD e de pesquisa funcionam de ponta a ponta.
 */
package pt.psoft.g1.psoftg1.bookmanagement.integration;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.TestSecurityConfig;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookView;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestSecurityConfig.class)
@Disabled
class BookFullIntegrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndRetrieveBookFromDatabase() throws Exception {
        // when: criar livro
        MvcResult result = mockMvc.perform(
                multipart("/api/books/9783161484100")
                    .file(new MockMultipartFile("photo", "photo.png", "image/png", new byte[0]))
                    .param("title", "The Hobbit")
                    .param("genre", "Fantasy")
                    .param("authors[]", "A1")
                    .param("description", "A journey")
                    .with(request -> { request.setMethod("PUT"); return request; })
            )
            .andExpect(status().isCreated())
            .andReturn();

        BookView response = objectMapper.readValue(result.getResponse().getContentAsString(), BookView.class);
        assertEquals("The Hobbit", response.getTitle());

        // then: confirmar persistência real
        Book dbBook = bookRepository.findByIsbn(response.getIsbn()).orElseThrow();
        assertEquals("The Hobbit", dbBook.getTitle().toString());
    }

    @Test
    void shouldListBooksFromDatabase() throws Exception {
        mockMvc.perform(
            multipart("/api/books/9783161484100")
                .file(new MockMultipartFile("photo", "photo.png", "image/png", new byte[0]))
                .param("title", "The Hobbit")
                .param("genre", "Fantasy")
                .param("authors[]", "A1")
                .param("description", "A journey")
                .with(request -> { request.setMethod("PUT"); return request; })
        ).andExpect(status().isCreated());

        mockMvc.perform(
            multipart("/api/books/9780306406157")
                .file(new MockMultipartFile("photo", "photo.png", "image/png", new byte[0]))
                .param("title", "The Hobbit Returns")
                .param("genre", "Fantasy")
                .param("authors[]", "A1")
                .param("description", "Another journey")
                .with(request -> { request.setMethod("PUT"); return request; })
        ).andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(get("/api/books")
                .param("title", "The Hobbit"))
            .andExpect(status().isOk())
            .andReturn();

        String json = result.getResponse().getContentAsString();
        assertTrue(json.contains("The Hobbit"));
    }

    @Test
    void shouldUpdateBookWithPatch() throws Exception {
        // Criar livro
        MvcResult result = mockMvc.perform(
                multipart("/api/books/9783161484100")
                    .file(new MockMultipartFile("photo", "photo.png", "image/png", new byte[0]))
                    .param("title", "The Hobbit")
                    .param("genre", "Fantasy")
                    .param("authors[]", "A1")
                    .param("description", "A journey")
                    .with(request -> { request.setMethod("PUT"); return request; })
            )
            .andExpect(status().isCreated())
            .andReturn();

        BookView created = objectMapper.readValue(result.getResponse().getContentAsString(), BookView.class);

        // Obter o ETag do header (remove as aspas)
        String etag = result.getResponse().getHeader("ETag").replace("\"", "");

        // Fazer PATCH para atualizar título
        String patchBody = "title=The Hobbit Updated";
        mockMvc.perform(
                patch("/api/books/" + created.getIsbn())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .header("If-Match", etag)
                    .content(patchBody)
            )
            .andExpect(status().isOk());

        // Confirmar atualização na BD
        Book updated = bookRepository.findByIsbn(created.getIsbn()).orElseThrow();
        assertEquals("The Hobbit Updated", updated.getTitle().toString());
    }

    @Test
    void shouldGetBookDetailsByIsbn() throws Exception {
        // Criar livro
        MvcResult result = mockMvc.perform(
                multipart("/api/books/9783161484100")
                    .file(new MockMultipartFile("photo", "photo.png", "image/png", new byte[0]))
                    .param("title", "The Hobbit")
                    .param("genre", "Fantasy")
                    .param("authors[]", "A1")
                    .param("description", "A journey")
                    .with(request -> { request.setMethod("PUT"); return request; })
            )
            .andExpect(status().isCreated())
            .andReturn();

        BookView created = objectMapper.readValue(result.getResponse().getContentAsString(), BookView.class);

        // Obter detalhes pelo ISBN
        MvcResult getResult = mockMvc.perform(get("/api/books/" + created.getIsbn()))
            .andExpect(status().isOk())
            .andReturn();

        BookView fetched = objectMapper.readValue(getResult.getResponse().getContentAsString(), BookView.class);
        assertEquals("The Hobbit", fetched.getTitle());
        assertEquals("Fantasy", fetched.getGenre());
    }
}
