package pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import pt.psoft.g1.psoftg1.bookmanagement.services.GenreBookCountDTO;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import jakarta.persistence.EntityManager;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GenreRepositoryRelationalImplTest {

    @Mock
    private SpringDataGenreRepository genreRepo;

    @Mock
    private GenreSQLMapper genreSQLMapper;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private GenreRepositoryRelationalImpl repository;

    private Genre sampleGenre;
    private GenreSQLDataModel sampleDataModel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleGenre = new Genre("Fiction");
        sampleGenre.setPk("PK1");
        sampleDataModel = new GenreSQLDataModel("PK1", "Fiction");
    }

    @Nested
    class OpaqueBoxTests {

        @Test
        void testFindAll_ReturnsGenres() {
            when(genreRepo.findAll()).thenReturn(List.of(sampleDataModel));
            when(genreSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleGenre);

            Iterable<Genre> result = repository.findAll();

            assertNotNull(result);
            assertTrue(result.iterator().hasNext());
            assertEquals("Fiction", result.iterator().next().getGenre());
        }

        @Test
        void testFindByString_Found() {
            when(genreRepo.findByString("Fiction")).thenReturn(Optional.of(sampleDataModel));
            when(genreSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleGenre);

            Optional<Genre> result = repository.findByString("Fiction");

            assertTrue(result.isPresent());
            assertEquals("Fiction", result.get().getGenre());
        }

        @Test
        void testFindByString_NotFound() {
            when(genreRepo.findByString("Unknown")).thenReturn(Optional.empty());

            Optional<Genre> result = repository.findByString("Unknown");

            assertFalse(result.isPresent());
        }

        @Test
        void testSave_Success() {
            when(genreSQLMapper.toDataModel(sampleGenre)).thenReturn(sampleDataModel);
            when(genreRepo.save(sampleDataModel)).thenReturn(sampleDataModel);
            when(genreSQLMapper.toDomain(sampleDataModel)).thenReturn(sampleGenre);

            Genre result = repository.save(sampleGenre);

            assertNotNull(result);
            assertEquals("Fiction", result.getGenre());
            verify(genreRepo, times(1)).save(any(GenreSQLDataModel.class));
        }

        @Test
        void testDelete_Success() {
            when(genreSQLMapper.toDataModel(sampleGenre)).thenReturn(sampleDataModel);
            doNothing().when(genreRepo).delete(sampleDataModel);

            repository.delete(sampleGenre);

            verify(genreRepo, times(1)).delete(sampleDataModel);
        }

        @Test
        void testFindTop5GenreByBookCount() {
            Page<GenreBookCountDTO> page = new PageImpl<>(List.of(mock(GenreBookCountDTO.class)));
            when(genreRepo.findTop5GenreByBookCount(any(PageRequest.class))).thenReturn(page);

            Page<GenreBookCountDTO> result = repository.findTop5GenreByBookCount(PageRequest.of(0, 5));

            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
    }
}
