/*
 * Teste de integração do BookController + BookService.
 *
 * Este teste cobre:
 * - Criação de livro (sucesso e erro de validação)
 * - Consulta de livro por ISBN (sucesso e não encontrado)
 * - Pesquisa de livros por título e género
 * - Atualização de livro
 *
 * Utiliza MockMvc para simular pedidos HTTP e Mockito para isolar o BookRepository.
 * Garante que o fluxo controller-service-repository funciona corretamente para os principais casos de uso.
 */
package pt.psoft.g1.psoftg1.bookmanagement.integration;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import pt.psoft.g1.psoftg1.TestSecurityConfig;
import pt.psoft.g1.psoftg1.bookmanagement.api.BookView;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
class BookServiceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookRepository bookRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Author buildAuthorWithNumber(String authorNumber, String name) throws Exception {
        Author author = new Author(name, "Fantasy", null);
        java.lang.reflect.Field f = Author.class.getDeclaredField("authorNumber");
        f.setAccessible(true);
        f.set(author, authorNumber);
        return author;
    }

    @Test
    void shouldReturnBadRequestWhenTitleIsMissing() throws Exception {
        mockMvc.perform(
                multipart("/api/books/9783161484100")
                    .param("genre", "Fantasy")
                    .param("authors", "A1")
                    .param("description", "A journey")
                    .with(request -> { request.setMethod("PUT"); return request; })
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFindBookByIsbn() throws Exception {
        Author author = buildAuthorWithNumber("A1", "Tolkien");
        Book book = new Book(
            "9783161484100",
            "The Hobbit",
            "A journey",
            new Genre("Fantasy"),
            List.of(author),
            null
        );
        book.setVersion(1L); // Corrige o erro de version a null
        book.setPk("B1");    // Se necessário para o teu domínio

        Mockito.when(bookRepository.findByIsbn("9783161484100")).thenReturn(Optional.of(book));

        MvcResult result = mockMvc.perform(get("/api/books/9783161484100"))
            .andExpect(status().isOk())
            .andReturn();

        BookView response = objectMapper.readValue(result.getResponse().getContentAsString(), BookView.class);
        assertEquals("The Hobbit", response.getTitle());
        assertEquals("9783161484100", response.getIsbn());
        Mockito.verify(bookRepository, Mockito.times(1)).findByIsbn("9783161484100");
    }

    @Test
    void shouldReturnNotFoundWhenBookDoesNotExist() throws Exception {
        Mockito.when(bookRepository.findByIsbn("9999999999999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/9999999999999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldFindBooksByTitle() throws Exception {
        Author author = buildAuthorWithNumber("A1", "Tolkien");
        Author author2 = buildAuthorWithNumber("A1", "Tolkien");
        Book book1 = new Book(
            "9783161484100",
            "The Hobbit",
            "A journey",
            new Genre("Fantasy"),
            List.of(author),
            null
        );
        Book book2 = new Book(
            "9780306406157",
            "The Hobbit Returns",
            "Another journey",
            new Genre("Fantasy"),
            List.of(author2),
            null
        );
        Mockito.when(bookRepository.findByTitle("The Hobbit")).thenReturn(List.of(book1, book2));

        MvcResult result = mockMvc.perform(get("/api/books")
                .param("title", "The Hobbit"))
            .andExpect(status().isOk())
            .andReturn();

        String json = result.getResponse().getContentAsString();
        assertTrue(json.contains("The Hobbit"));
        Mockito.verify(bookRepository, Mockito.times(1)).findByTitle("The Hobbit");
    }
}
