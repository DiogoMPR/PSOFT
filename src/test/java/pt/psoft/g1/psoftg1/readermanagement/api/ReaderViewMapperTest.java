package pt.psoft.g1.psoftg1.readermanagement.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderNumber;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ReaderViewMapper}.
 * <p>
 * These opaque-box tests validate the external behavior of the {@code ReaderViewMapper}
 * abstract mapper class. The focus is on testing methods that contain explicit logic:
 * {@link ReaderViewMapper#generatePhotoUrl(ReaderDetails)} and
 * {@link ReaderViewMapper#mapInterestList(List)}.
 * </p>
 */
class ReaderViewMapperTest {

    private ReaderViewMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = mock(ReaderViewMapper.class, Mockito.CALLS_REAL_METHODS);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {


        /**
         * Ensures that mapInterestList() returns an empty list for null or empty input.
         */
        @Test
        void shouldReturnEmptyListWhenInterestListIsNullOrEmpty() {
            assertTrue(mapper.mapInterestList(null).isEmpty(),
                    "Expected empty list when input is null");
            assertTrue(mapper.mapInterestList(List.of()).isEmpty(),
                    "Expected empty list when input is empty");
        }

        /**
         * Ensures that mapInterestList() maps Genre objects to their genre strings.
         */
        @Test
        void shouldMapGenreListToStringList() {
            Genre mockGenre1 = mock(Genre.class);
            Genre mockGenre2 = mock(Genre.class);
            when(mockGenre1.getGenre()).thenReturn("Mystery");
            when(mockGenre2.getGenre()).thenReturn("Drama");

            List<String> result = mapper.mapInterestList(List.of(mockGenre1, mockGenre2));

            assertEquals(2, result.size(), "Expected two genre names");
            assertTrue(result.contains("Mystery"), "Expected 'Mystery' in list");
            assertTrue(result.contains("Drama"), "Expected 'Drama' in list");
        }
    }
}