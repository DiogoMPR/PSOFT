package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import static org.junit.jupiter.api.Assertions.*;

class GenreSQLMapperTest {

    @Nested
    class OpaqueBoxTests {

        private final GenreSQLMapper mapper = new GenreSQLMapper();

        @Test
        void testToDataModel_WithValidGenre_ReturnsCorrectDataModel() {
            Genre genre = new Genre("Fiction");
            genre.setPk("PK1");

            GenreSQLDataModel dataModel = mapper.toDataModel(genre);

            assertNotNull(dataModel);
            assertEquals("PK1", dataModel.getPk());
            assertEquals("Fiction", dataModel.getGenre());
        }

        @Test
        void testToDataModel_WithNullGenre_ReturnsNull() {
            assertNull(mapper.toDataModel(null));
        }

        @Test
        void testToDomain_WithValidDataModel_ReturnsCorrectDomain() {
            GenreSQLDataModel dataModel = new GenreSQLDataModel("PK2", "History");

            Genre genre = mapper.toDomain(dataModel);

            assertNotNull(genre);
            assertEquals("History", genre.getGenre());
            assertEquals("PK2", genre.getPk());
        }

        @Test
        void testToDomain_WithNullDataModel_ReturnsNull() {
            assertNull(mapper.toDomain(null));
        }

        @Test
        void testToDomain_AndBackToDataModel_PreservesFields() {
            Genre original = new Genre("Science");
            original.setPk("PK3");

            GenreSQLDataModel dataModel = mapper.toDataModel(original);
            Genre result = mapper.toDomain(dataModel);

            assertEquals(original.getGenre(), result.getGenre());
            assertEquals(original.getPk(), result.getPk());
        }
    }
}
