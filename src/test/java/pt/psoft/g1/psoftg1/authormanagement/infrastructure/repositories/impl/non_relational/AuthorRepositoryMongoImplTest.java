package pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import pt.psoft.g1.psoftg1.authormanagement.api.AuthorLendingView;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo.AuthorMongoDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorMongoMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthorRepositoryMongoImplTest {

    @Mock
    private SpringDataAuthorMongoRepository mongoRepo;

    @Mock
    private AuthorMongoMapper mongoMapper;

    @Mock
    private MongoTemplate mongoTemplate;

    private AuthorRepositoryMongoImpl repository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        repository = new AuthorRepositoryMongoImpl(mongoRepo, mongoMapper, mongoTemplate);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void findByAuthorNumber_ShouldReturnMappedAuthor_WhenExists() {
            AuthorMongoDataModel model = new AuthorMongoDataModel();
            Author expected = new Author("John Doe", "Bio", "photo.png");

            when(mongoRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.of(model));
            when(mongoMapper.toDomain(model)).thenReturn(expected);

            Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");

            assertTrue(result.isPresent());
            assertEquals(expected, result.get());
        }

        @Test
        void findByAuthorNumber_ShouldReturnEmpty_WhenNotFound() {
            when(mongoRepo.findByAuthorNumber("FGHJKFSDF")).thenReturn(Optional.empty());
            Optional<Author> result = repository.findByAuthorNumber("FGHJKFSDF");
            assertTrue(result.isEmpty());
        }

        @Test
        void searchByNameNameStartsWith_ShouldReturnMappedList() {
            AuthorMongoDataModel model = new AuthorMongoDataModel();
            Author author = new Author("John", "Bio", "photo.png");
            when(mongoRepo.searchByNameNameStartsWith("J")).thenReturn(List.of(model));
            when(mongoMapper.toDomain(model)).thenReturn(author);

            List<Author> result = repository.searchByNameNameStartsWith("J");

            assertEquals(1, result.size());
            assertEquals(author, result.get(0));
        }

        @Test
        void searchByNameName_ShouldReturnMappedList() {
            AuthorMongoDataModel model = new AuthorMongoDataModel();
            Author author = new Author("Ana", "Bio", "photo.png");
            when(mongoRepo.searchByNameName("Ana")).thenReturn(List.of(model));
            when(mongoMapper.toDomain(model)).thenReturn(author);

            List<Author> result = repository.searchByNameName("Ana");

            assertEquals(1, result.size());
            assertEquals(author, result.get(0));
        }

        @Test
        void save_ShouldMapAndReturnSavedAuthor() {
            Author domain = new Author("Carl", "Bio", "photo.png");
            AuthorMongoDataModel dataModel = new AuthorMongoDataModel();
            AuthorMongoDataModel savedModel = new AuthorMongoDataModel();
            Author expected = new Author("Carl", "Bio", "photo.png");

            when(mongoMapper.toDataModel(domain)).thenReturn(dataModel);
            when(mongoRepo.save(dataModel)).thenReturn(savedModel);
            when(mongoMapper.toDomain(savedModel)).thenReturn(expected);

            Author result = repository.save(domain);

            assertEquals(expected, result);
        }

        @Test
        void delete_ShouldCallRepoDeleteWithMappedModel() {
            Author domain = new Author("Lisa", "Bio", "photo.png");
            AuthorMongoDataModel model = new AuthorMongoDataModel();

            when(mongoMapper.toDataModel(domain)).thenReturn(model);

            repository.delete(domain);

            verify(mongoRepo, times(1)).delete(model);
        }

        @Test
        void findAll_ShouldReturnAllMappedAuthors() {
            AuthorMongoDataModel model1 = new AuthorMongoDataModel();
            AuthorMongoDataModel model2 = new AuthorMongoDataModel();
            Author author1 = new Author("Mike", "Bio", "a.png");
            Author author2 = new Author("Anna", "Bio", "b.png");

            when(mongoRepo.findAll()).thenReturn(List.of(model1, model2));
            when(mongoMapper.toDomain(model1)).thenReturn(author1);
            when(mongoMapper.toDomain(model2)).thenReturn(author2);

            Iterable<Author> result = repository.findAll();

            List<Author> resultList = new ArrayList<>();
            result.forEach(resultList::add);

            assertEquals(2, resultList.size());
            assertTrue(resultList.contains(author1));
            assertTrue(resultList.contains(author2));
        }
    }
}