/**
 * Unit tests for AuthorRepositoryRelationalImpl using Mockito to isolate repository behavior
 * (Opaque-Box tests).
 *
 * Purpose:
 * - Verify that AuthorRepositoryRelationalImpl correctly delegates to the underlying
 *   SpringDataAuthorRepository and uses AuthorSQLMapper to convert between domain and
 *   data-model representations.
 * - Validate both return values and interactions (method calls) with mocks.
 *
 * Test fixture and setup:
 * - Mocks:
 *     - SpringDataAuthorRepository sqlRepo : simulates relational DB operations.
 *     - AuthorSQLMapper sqlMapper          : maps between Author (domain) and
 *                                            AuthorSQLDataModel (persistence).
 * - System under test (SUT):
 *     - AuthorRepositoryRelationalImpl repository (with mocks injected).
 * - Shared sample objects created in @BeforeEach:
 *     - sampleAuthor    : a domain Author instance ("John Doe") with authorNumber and version.
 *     - sampleDataModel : corresponding AuthorSQLDataModel with the same fields.
 *
 * Tests included (high-level descriptions):
 *
 * - testFindByAuthorNumber_Found
 *   Verifies that when the underlying repository returns an Optional of the data-model,
 *   the repository maps it to a domain Author and returns a present Optional.
 *   Also checks that sqlRepo.findByAuthorNumber and sqlMapper.toDomain are each invoked once.
 *
 * - testFindByAuthorNumber_NotFound
 *   Verifies that when the underlying repository returns Optional.empty(), the repository
 *   returns an empty Optional and does not call the mapper.
 *
 * - testSearchByNameStartsWith
 *   Verifies that searchByNameNameStartsWith delegates to sqlRepo, maps each returned
 *   data-model to a domain Author and returns the expected list of Authors.
 *
 * - testSearchByNameStartsWith_NoMatches
 *   Verifies that an empty list from the underlying repository results in an empty list
 *   returned by the repository.
 *
 * - testSearchByNameExact
 *   Verifies exact-name search delegation, mapping and return of results.
 *
 * - testSave
 *   Verifies that saving a domain Author:
 *     - maps the domain object to a data-model using sqlMapper.toDataModel,
 *     - calls sqlRepo.save with the mapped data-model,
 *     - maps the returned data-model back to a domain object before returning.
 *   Also checks that sqlRepo.save is invoked.
 *
 * - testDelete
 *   Verifies that deleting a domain Author maps it to a data-model and calls
 *   sqlRepo.delete with that data-model.
 *
 * - testFindAll
 *   Verifies that repository.findAll delegates to sqlRepo.findAll, maps returned
 *   data-models to domain Authors and returns an iterable containing the results.
 *
 * - testFindCoAuthors
 *   Verifies retrieval of co-authors by author number: the repository delegates to
 *   sqlRepo.findCoAuthorsByAuthorNumber, maps each data-model to a domain Author and
 *   returns the expected list.
 *
 * - testFindTopAuthorsByLendings
 *   Verifies that repository.findTopAuthorByLendings delegates to a paginated query on
 *   the underlying repository (sqlRepo.findTopAuthorByLendings) and returns the Page
 *   of AuthorLendingView as-is. Confirms pagination parameters are passed through.
 *
 * - testSearchMultipleAuthors
 *   Verifies handling of multiple results: when sqlRepo returns several data-models,
 *   each is mapped and all domain Authors are returned. Confirms presence of both
 *   expected author names in the results.
 *
 * Verification emphases:
 * - Correct delegation to sqlRepo for CRUD and query operations.
 * - Proper use of sqlMapper for conversions in both directions (toDataModel / toDomain).
 * - Correct handling of Optional, empty collections, and pagination (Pageable / Page).
 * - Interaction assertions (verify) for critical operations (find, save, delete, queries).
 *
 * Notes and testing strategy:
 * - Tests are isolated unit tests: no integration with a real database or Spring context.
 * - Mockito stubs are used to simulate repository responses and mapping behavior,
 *   enabling verification of interactions and returned values.
 * - The tests focus on behavioral correctness of the repository implementation rather
 *   than internal data-model structure or mapper implementation (those are mocked).
 */
package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorSQLMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthorRepositoryRelational - Opaque-Box Tests")
class AuthorRepositoryRelationalTest {

    @Mock
    private SpringDataAuthorRepository sqlRepo;

    @Mock
    private AuthorSQLMapper sqlMapper;

    @InjectMocks
    private AuthorRepositoryRelationalImpl repository;

    private Author sampleAuthor;
    private AuthorSQLDataModel sampleDataModel;

    @BeforeEach
    void setUp() {
        sampleAuthor = new Author("John Doe", "Biography", "photo.jpg");
        sampleAuthor.setAuthorNumber("FGHJKFSDF");
        sampleAuthor.setVersion(1L);

        sampleDataModel = new AuthorSQLDataModel(
                "FGHJKFSDF", "John Doe", "Biography", "photo.jpg", 1L
        );
    }

    @Test
    @DisplayName("Should find author by number when exists")
    void testFindByAuthorNumber_Found() {
        // Arrange
        when(sqlRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(sampleDataModel));
        when(sqlMapper.toDomain(sampleDataModel)).thenReturn(sampleAuthor);

        // Act
        Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
        verify(sqlRepo, times(1)).findByAuthorNumber("FGHJKFSDF");
        verify(sqlMapper, times(1)).toDomain(sampleDataModel);
    }

    @Test
    @DisplayName("Should return empty when author not found by number")
    void testFindByAuthorNumber_NotFound() {
        // Arrange
        when(sqlRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.empty());

        // Act
        Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");

        // Assert
        assertFalse(result.isPresent());
        verify(sqlRepo, times(1)).findByAuthorNumber("FGHJKFSDF");
        verify(sqlMapper, never()).toDomain(any());
    }

    @Test
    @DisplayName("Should search authors by name prefix")
    void testSearchByNameStartsWith() {
        // Arrange
        List<AuthorSQLDataModel> dataModels = Arrays.asList(sampleDataModel);
        when(sqlRepo.searchByNameNameStartsWith("John")).thenReturn(dataModels);
        when(sqlMapper.toDomain(sampleDataModel)).thenReturn(sampleAuthor);

        // Act
        List<Author> result = repository.searchByNameNameStartsWith("John");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(sqlRepo, times(1)).searchByNameNameStartsWith("John");
    }

    @Test
    @DisplayName("Should return empty list when no authors match name prefix")
    void testSearchByNameStartsWith_NoMatches() {
        // Arrange
        when(sqlRepo.searchByNameNameStartsWith("Unknown")).thenReturn(Collections.emptyList());

        // Act
        List<Author> result = repository.searchByNameNameStartsWith("Unknown");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should search authors by exact name")
    void testSearchByNameExact() {
        // Arrange
        List<AuthorSQLDataModel> dataModels = Arrays.asList(sampleDataModel);
        when(sqlRepo.searchByNameName("John Doe")).thenReturn(dataModels);
        when(sqlMapper.toDomain(sampleDataModel)).thenReturn(sampleAuthor);

        // Act
        List<Author> result = repository.searchByNameName("John Doe");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    @DisplayName("Should save author successfully")
    void testSave() {
        // Arrange
        when(sqlMapper.toDataModel(sampleAuthor)).thenReturn(sampleDataModel);
        when(sqlRepo.save(sampleDataModel)).thenReturn(sampleDataModel);
        when(sqlMapper.toDomain(sampleDataModel)).thenReturn(sampleAuthor);

        // Act
        Author result = repository.save(sampleAuthor);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(sqlRepo, times(1)).save(any(AuthorSQLDataModel.class));
    }

    @Test
    @DisplayName("Should delete author")
    void testDelete() {
        // Arrange
        when(sqlMapper.toDataModel(sampleAuthor)).thenReturn(sampleDataModel);
        doNothing().when(sqlRepo).delete(any(AuthorSQLDataModel.class));

        // Act
        repository.delete(sampleAuthor);

        // Assert
        verify(sqlRepo, times(1)).delete(any(AuthorSQLDataModel.class));
    }

    @Test
    @DisplayName("Should find all authors")
    void testFindAll() {
        // Arrange
        List<AuthorSQLDataModel> dataModels = Arrays.asList(sampleDataModel);
        when(sqlRepo.findAll()).thenReturn(dataModels);
        when(sqlMapper.toDomain(sampleDataModel)).thenReturn(sampleAuthor);

        // Act
        Iterable<Author> result = repository.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
        verify(sqlRepo, times(1)).findAll();
    }

    @Test
    @DisplayName("Should find co-authors by author number")
    void testFindCoAuthors() {
        // Arrange
        Author coAuthor = new Author("Jane Doe", "Co-author bio", null);
        AuthorSQLDataModel coAuthorData = new AuthorSQLDataModel(
                "FGHJKFSDF", "Jane Doe", "Co-author bio", null, 1L
        );
        
        when(sqlRepo.findCoAuthorsByAuthorNumber("FGHJKFSDF")).thenReturn(Arrays.asList(coAuthorData));
        when(sqlMapper.toDomain(coAuthorData)).thenReturn(coAuthor);

        // Act
        List<Author> result = repository.findCoAuthorsByAuthorNumber("FGHJKFSDF");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Jane Doe", result.get(0).getName());
    }

    @Test
    @DisplayName("Should find top authors by lendings")
    void testFindTopAuthorsByLendings() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        AuthorLendingView lendingView = mock(AuthorLendingView.class);
        Page<AuthorLendingView> page = new PageImpl<>(Arrays.asList(lendingView));
        
        when(sqlRepo.findTopAuthorByLendings(pageable)).thenReturn(page);

        // Act
        Page<AuthorLendingView> result = repository.findTopAuthorByLendings(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(sqlRepo, times(1)).findTopAuthorByLendings(pageable);
    }

    @Test
    @DisplayName("Should handle multiple authors in search results")
    void testSearchMultipleAuthors() {
        // Arrange
        Author author2 = new Author("John Smith", "Another bio", null);
        AuthorSQLDataModel dataModel2 = new AuthorSQLDataModel(
                "FGHJKFSDF", "John Smith", "Another bio", null, 1L
        );
        
        when(sqlRepo.searchByNameNameStartsWith("John"))
            .thenReturn(Arrays.asList(sampleDataModel, dataModel2));
        when(sqlMapper.toDomain(sampleDataModel)).thenReturn(sampleAuthor);
        when(sqlMapper.toDomain(dataModel2)).thenReturn(author2);

        // Act
        List<Author> result = repository.searchByNameNameStartsWith("John");

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(a -> a.getName().equals("John Doe")));
        assertTrue(result.stream().anyMatch(a -> a.getName().equals("John Smith")));
    }
}
