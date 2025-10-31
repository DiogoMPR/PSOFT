/*
 * Teste de integração entre AuthorService e lógica de domínio (sem persistência real).
 *
 * O objetivo deste teste é garantir que o AuthorService aplica corretamente as regras de negócio
 * e validações do domínio Author, sem depender de infraestrutura de persistência real.
 *
 * Este teste cobre:
 * - Criação de autor com dados válidos
 * - Erro ao criar autor com nome nulo
 * - Erro ao criar autor com bio nula ou demasiado longa
 * - Garantia de que o domínio lança exceções apropriadas para dados inválidos
 */
package pt.psoft.g1.psoftg1.authormanagement.integration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.mockito.Mockito;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;

import pt.psoft.g1.psoftg1.authormanagement.services.AuthorService;
import pt.psoft.g1.psoftg1.authormanagement.services.CreateAuthorRequest;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AuthorServiceDomainIntegrationTest {

    @Autowired
    private AuthorService authorService;

    @MockBean
    private AuthorRepository authorRepository;

    @Test
    void shouldCreateAuthorWithValidData() {
        CreateAuthorRequest req = new CreateAuthorRequest("Tolkien", "Fantasy", null, null);
        Mockito.when(authorRepository.save(Mockito.any())).thenAnswer(inv -> inv.getArgument(0));

        Author saved = authorService.create(req);

        assertEquals("Tolkien", saved.getName());
        assertEquals("Fantasy", saved.getBio());
        assertNotNull(saved.getAuthorNumber());
        assertEquals(1L, saved.getVersion());
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        CreateAuthorRequest req = new CreateAuthorRequest(null, "Fantasy", null, null);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> authorService.create(req));
        assertTrue(ex.getMessage().toLowerCase().contains("name"));
        Mockito.verify(authorRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldThrowExceptionWhenBioIsNull() {
        CreateAuthorRequest req = new CreateAuthorRequest("Tolkien", null, null, null);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> authorService.create(req));
        assertTrue(ex.getMessage().toLowerCase().contains("bio"));
        Mockito.verify(authorRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldThrowExceptionWhenBioIsTooLong() {
        String longBio = "a".repeat(5000);
        CreateAuthorRequest req = new CreateAuthorRequest("Tolkien", longBio, null, null);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> authorService.create(req));
        assertTrue(ex.getMessage().toLowerCase().contains("maximum"));
        Mockito.verify(authorRepository, Mockito.never()).save(Mockito.any());
    }
}
