package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import static org.junit.jupiter.api.Assertions.*;

class GenreRedisMapperTest {

    @Nested
    class OpaqueBoxTests {

        private final GenreRedisMapper mapper = new GenreRedisMapper();

        @Test
        void testToDataModel_WithValidGenre_ReturnsCorrectDataModel() {
            Genre genre = new Genre("Fantasy");
            genre.setPk("PK10");

            GenreRedisDataModel dataModel = mapper.toDataModel(genre);

            assertNotNull(dataModel);
            assertEquals("PK10", dataModel.getPk());
            assertEquals("Fantasy", dataModel.getGenre());
        }

        @Test
        void testToDataModel_WithNullGenre_ReturnsNull() {
            assertNull(mapper.toDataModel(null));
        }

        @Test
        void testToDomain_WithValidDataModel_ReturnsCorrectDomain() {
            GenreRedisDataModel dataModel = new GenreRedisDataModel("PK11", "Thriller");

            Genre genre = mapper.toDomain(dataModel);

            assertNotNull(genre);
            assertEquals("Thriller", genre.getGenre());
            assertEquals("PK11", genre.getPk());
        }

        @Test
        void testToDomain_WithNullDataModel_ReturnsNull() {
            assertNull(mapper.toDomain(null));
        }

        @Test
        void testToDomain_AndBackToDataModel_PreservesFields() {
            Genre original = new Genre("Biography");
            original.setPk("PK12");

            GenreRedisDataModel dataModel = mapper.toDataModel(original);
            Genre result = mapper.toDomain(dataModel);

            assertEquals(original.getGenre(), result.getGenre());
            assertEquals(original.getPk(), result.getPk());
        }
    }
}
