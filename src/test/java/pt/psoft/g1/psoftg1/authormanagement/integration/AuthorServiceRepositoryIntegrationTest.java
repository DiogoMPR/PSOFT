/**
 * Integration tests for AuthorService with a mocked AuthorRepository.
 *
 * <p>Runs with Spring's test support (@SpringBootTest) while replacing the real
 * repository with a Mockito mock (@MockBean). The service under test is injected
 * (@Autowired). These tests validate the interaction and business logic handled
 * by AuthorService when delegating persistence and retrieval operations to the
 * repository.</p>
 *
 * Test cases:
 * - shouldCreateAuthorSuccessfully
 *   - Scenario: Given a valid CreateAuthorRequest.
 *   - Setup: The repository mock returns a pre-populated Author when save(...) is called.
 *   - Expectations: Service returns an Author with the expected name and generated
 *     author number; repository.save(...) is invoked exactly once.
 *
 * - shouldThrowExceptionWhenNameIsNull
 *   - Scenario: Given a CreateAuthorRequest with a null name (invalid input).
 *   - Expectations: Service creation throws an exception and the repository's save(...)
 *     method is never invoked.
 *
 * - shouldFindAuthorByNumber
 *   - Scenario: Given an existing author identified by author number.
 *   - Setup: The repository mock returns an Optional containing the Author for the
 *     requested author number.
 *   - Expectations: Service returns a non-empty Optional with the correct author;
 *     repository.findByAuthorNumber(...) is invoked exactly once.
 *
 * - shouldReturnEmptyWhenAuthorNotFound
 *   - Scenario: Lookup of a non-existent author number.
 *   - Setup: The repository mock returns Optional.empty().
 *   - Expectations: Service returns an empty Optional.
 *
 * - shouldSearchAuthorsByName
 *   - Scenario: Search authors by a name prefix.
 *   - Setup: The repository mock returns a list of matching authors for the given
 *     prefix.
 *   - Expectations: Service returns the list of results and invokes the repository's
 *     search method exactly once.
 *
 * Notes:
 * - These tests focus on verifying the service's validation, delegation to the
 *   repository, and handling of Optional and collection results. They do not
 *   exercise the actual persistence layer since the repository is mocked.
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
