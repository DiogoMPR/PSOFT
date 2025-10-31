/*
 * Teste de integração entre BookService e lógica de domínio (sem persistência real).
 *
 * O objetivo deste teste é garantir que o BookService aplica corretamente as regras de negócio
 * e validações do domínio Book, sem depender de infraestrutura de persistência real.
 *
 * Este teste cobre:
 * - Criação de livro com dados válidos
 * - Erro ao criar livro com título nulo
 * - Erro ao criar livro com género nulo ou inválido
 * - Garantia de que o domínio lança exceções apropriadas para dados inválidos
 */
package pt.psoft.g1.psoftg1.bookmanagement.integration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.mockito.Mockito;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import pt.psoft.g1.psoftg1.bookmanagement.services.BookService;
import pt.psoft.g1.psoftg1.bookmanagement.services.CreateBookRequest;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookServiceDomainIntegrationTest {

    @Autowired
    private BookService bookService;

    @MockBean
    private BookRepository bookRepository;

    @MockBean
    private pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository genreRepository;

    @MockBean
    private pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository authorRepository;

    @Test
    void shouldCreateBookWithValidData() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle("The Hobbit");
        req.setGenre("Fantasy");
        req.setAuthors(List.of("A1"));
        Mockito.when(genreRepository.findByString("Fantasy")).thenReturn(Optional.of(new Genre("Fantasy")));
        Mockito.when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(new Author("Tolkien", "Fantasy", null)));
        Mockito.when(bookRepository.save(Mockito.any())).thenAnswer(inv -> inv.getArgument(0));

        Book saved = bookService.create(req, "9783161484100");

        assertEquals("The Hobbit", saved.getTitle().toString());
        assertEquals("Fantasy", saved.getGenre().toString());
        assertEquals("9783161484100", saved.getIsbn());
        assertEquals(1, saved.getAuthors().size());
    }

    @Test
    void shouldThrowExceptionWhenTitleIsNull() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle(null);
        req.setGenre("Fantasy");
        req.setAuthors(List.of("A1"));

        Mockito.when(genreRepository.findByString("Fantasy")).thenReturn(Optional.of(new Genre("Fantasy")));
        Mockito.when(authorRepository.findByAuthorNumber("A1")).thenReturn(Optional.of(new Author("Tolkien", "Fantasy", null)));

        assertThrows(Exception.class, () -> bookService.create(req, "9783161484100"));
        Mockito.verify(bookRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldThrowExceptionWhenGenreIsNull() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle("The Hobbit");
        req.setGenre(null);
        req.setAuthors(List.of("A1"));

        assertThrows(Exception.class, () -> bookService.create(req, "9783161484100"));
        Mockito.verify(bookRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldThrowExceptionWhenAuthorListIsEmpty() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle("The Hobbit");
        req.setGenre("Fantasy");
        req.setAuthors(List.of());

        Mockito.when(genreRepository.findByString("Fantasy")).thenReturn(Optional.of(new Genre("Fantasy")));

        assertThrows(Exception.class, () -> bookService.create(req, "9783161484100"));
        Mockito.verify(bookRepository, Mockito.never()).save(Mockito.any());
    }
}
