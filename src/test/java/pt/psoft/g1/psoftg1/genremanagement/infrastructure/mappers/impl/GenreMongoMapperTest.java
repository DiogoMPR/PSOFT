package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GenreMongoMapper}.
 *
 * <p>These tests verify that conversions between {@link Genre}
 * and {@link GenreMongoDataModel} work correctly from an external behavior
 * perspective, without inspecting internal implementation details.</p>
 */
class GenreMongoMapperTest {

    private final GenreMongoMapper mapper = new GenreMongoMapper();

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that converting a valid {@link GenreMongoDataModel}
         * to a {@link Genre} domain object works correctly.
         */
        @Test
        void shouldMapDataModelToDomainSuccessfully() {
            GenreMongoDataModel dataModel = new GenreMongoDataModel("Fantasy");
            dataModel.setPk("1L");

            Genre domain = mapper.toDomain(dataModel);

            assertNotNull(domain, "Domain object should not be null");
            assertEquals("Fantasy", domain.getGenre(), "Genre name should match");
            assertEquals("1L", domain.getPk(), "Primary key should be correctly parsed as Long");
        }

        /**
         * Verifies that converting a {@link GenreMongoDataModel} with an invalid ID
         * ignores the ID parsing error gracefully.
         */
        @Test
        void shouldHandleInvalidPkGracefullyWhenMappingToDomain() {
            GenreMongoDataModel dataModel = new GenreMongoDataModel("Mystery");
            dataModel.setPk("invalid");

            Genre domain = mapper.toDomain(dataModel);

            assertNotNull(domain, "Domain object should not be null");
            assertEquals("Mystery", domain.getGenre(), "Genre name should remain intact");
        }

        /**
         * Verifies that a null {@link GenreMongoDataModel} returns null when mapped to domain.
         */
        @Test
        void shouldReturnNullWhenMappingNullDataModelToDomain() {
            assertNull(mapper.toDomain(null), "Mapping null data model should return null");
        }

        /**
         * Verifies that converting a valid {@link Genre} domain object
         * to a {@link GenreMongoDataModel} works correctly.
         */
        @Test
        void shouldMapDomainToDataModelSuccessfully() {
            Genre domain = new Genre("Horror");
            domain.setPk("42L");

            GenreMongoDataModel dataModel = mapper.toDataModel(domain);

            assertNotNull(dataModel, "Data model should not be null");
            assertEquals("Horror", dataModel.getGenre(), "Genre name should match");
            assertEquals("42L", dataModel.getPk(), "Primary key should be converted to String");
        }

        /**
         * Verifies that a {@link Genre} domain object without ID
         * is still mapped correctly to {@link GenreMongoDataModel}.
         */
        @Test
        void shouldMapDomainWithoutPkToDataModelSuccessfully() {
            Genre domain = new Genre("Adventure");

            GenreMongoDataModel dataModel = mapper.toDataModel(domain);

            assertNotNull(dataModel, "Data model should not be null");
            assertEquals("Adventure", dataModel.getGenre(), "Genre name should match");
            assertNull(dataModel.getPk(), "Primary key should remain null if not set");
        }

        /**
         * Verifies that a null {@link Genre} returns null when mapped to data model.
         */
        @Test
        void shouldReturnNullWhenMappingNullDomainToDataModel() {
            assertNull(mapper.toDataModel(null), "Mapping null domain should return null");
        }
    }
}