/*
 * Teste de integração do AuthorService + AuthorRepository (mockado).
 *
 * Este teste cobre:
 * - Criação de autor com dados válidos
 * - Erro ao tentar criar autor sem nome
 * - Consulta de autor existente e inexistente
 * - Pesquisa por nome (lista)
 *
 * Verifica o fluxo de lógica de negócio entre Service e Repository.
 */
package pt.psoft.g1.psoftg1.authormanagement.integration;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import pt.psoft.g1.psoftg1.authormanagement.services.AuthorService;
import pt.psoft.g1.psoftg1.authormanagement.services.CreateAuthorRequest;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AuthorServiceRepositoryIntegrationTest {

    @Autowired
    private AuthorService authorService;

    @MockBean
    private AuthorRepository authorRepository;

    @Test
    void shouldCreateAuthorSuccessfully() {
        // given
        CreateAuthorRequest req = new CreateAuthorRequest("Tolkien", "Fantasy", null, null);
        Author savedAuthor = new Author("Tolkien", "Fantasy", null);
        savedAuthor.setAuthorNumber("A1");
        savedAuthor.setVersion(1L);

        Mockito.when(authorRepository.save(Mockito.any())).thenReturn(savedAuthor);

        // when
        Author result = authorService.create(req);

        // then
        assertEquals("Tolkien", result.getName());
        assertEquals("A1", result.getAuthorNumber());
        Mockito.verify(authorRepository, Mockito.times(1)).save(Mockito.any());
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        CreateAuthorRequest req = new CreateAuthorRequest(null, "Bio", null, null);

        assertThrows(Exception.class, () ->
            authorService.create(req)
        );

        Mockito.verify(authorRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldFindAuthorByNumber() {
        Author author = new Author("Tolkien", "Fantasy", null);
        author.setAuthorNumber("A1");

        Mockito.when(authorRepository.findByAuthorNumber("A1"))
               .thenReturn(Optional.of(author));

        Optional<Author> found = authorService.findByAuthorNumber("A1");

        assertTrue(found.isPresent());
        assertEquals("Tolkien", found.get().getName());
        Mockito.verify(authorRepository, Mockito.times(1)).findByAuthorNumber("A1");
    }

    @Test
    void shouldReturnEmptyWhenAuthorNotFound() {
        Mockito.when(authorRepository.findByAuthorNumber("A2")).thenReturn(Optional.empty());

        Optional<Author> result = authorService.findByAuthorNumber("A2");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldSearchAuthorsByName() {
        Author a1 = new Author("Tolkien", "Fantasy", null);
        Author a2 = new Author("Tolkien Jr", "Fantasy", null);

        Mockito.when(authorRepository.searchByNameNameStartsWith("Tolkien"))
               .thenReturn(List.of(a1, a2));

        List<Author> result = authorService.findByName("Tolkien");

        assertEquals(2, result.size());
        Mockito.verify(authorRepository, Mockito.times(1)).searchByNameNameStartsWith("Tolkien");
    }
}
