package pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreMongoMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.BirthDateMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.PhoneNumberMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderDetailsMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderNumberMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.ReaderMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ReaderDetailsMongoMapper}.
 *
 * <p>Opaque-box tests verifying only the external behavior of public methods.</p>
 */
class ReaderDetailsMongoMapperTest {

    private ReaderRepository readerRepository;
    private GenreRepository genreRepository;
    private GenreMongoMapper genreMongoMapper;
    private ReaderDetailsMongoMapper mapper;

    private Reader reader;
    private ReaderDetails domainDetails;
    private ReaderDetailsMongoDataModel dataModel;

    @BeforeEach
    void setUp() {
        readerRepository = mock(ReaderRepository.class);
        genreRepository = mock(GenreRepository.class);
        genreMongoMapper = mock(GenreMongoMapper.class);
        mapper = new ReaderDetailsMongoMapper(genreRepository, genreMongoMapper);


        reader = new Reader("john_doe", "Password123");
        domainDetails = new ReaderDetails(
                1001,
                reader,
                "1990-05-20",
                "912345678",
                true,
                false,
                true,
                "photo/path.png",
                List.of(new Genre("Horror"), new Genre("Fantasy"))
        );

        ReaderMongoDataModel readerMongo = new ReaderMongoDataModel("john_doe", "Password123", new Role(Role.READER));
        dataModel = new ReaderDetailsMongoDataModel(
                "1",
                2L,
                readerMongo,
                new ReaderNumberMongoDataModel("1001"),
                new BirthDateMongoDataModel(LocalDate.of(1990, 5, 20)),
                new PhoneNumberMongoDataModel("912345678"),
                true,
                false,
                true,
                "photo/path.png",
                List.of(new GenreMongoDataModel("Horror"), new GenreMongoDataModel("Fantasy"))
        );
    }


    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void testNullInputReturnsNull() {
            assertNull(mapper.toDataModel(null));
        }

        @Test
        void testDomainToMongoMapping() {
            when(genreMongoMapper.toDataModel(any())).thenReturn(new GenreMongoDataModel("Horror"));

            ReaderDetailsMongoDataModel model = mapper.toDataModel(domainDetails);

            assertNotNull(model);
            assertEquals("912345678", model.getPhoneNumber().getPhoneNumber());
            assertTrue(model.isGdprConsent());
            assertFalse(model.isMarketingConsent());
            assertTrue(model.isThirdPartySharingConsent());
            assertNotNull(model.getReader());
            verify(genreMongoMapper, atLeastOnce()).toDataModel(any());
        }

        @Test
        void testNullFieldsThrowException() {
            Reader dummyReader = new Reader("dummy_user", "Password123!");

            assertThrows(IllegalArgumentException.class, () -> {
                new ReaderDetails(
                        1002,
                        dummyReader,
                        null,
                        null,
                        false,
                        false,
                        false,
                        null,
                        null
                );
            });
        }

        @Test
        void testNullDataModelReturnsNull() {
            assertNull(mapper.toDomain(null));
        }

        @Test
        void testMongoToDomainMapping() {
            when(readerRepository.findByUsername("john_doe")).thenReturn(Optional.of(domainDetails));
            when(genreMongoMapper.toDomain(any())).thenReturn(new Genre("Horror"));

            ReaderDetails result = mapper.toDomain(dataModel);

            assertNotNull(result);
            assertEquals("912345678", result.getPhoneNumber());
            assertEquals("1990-5-20", result.getBirthDate().toString());
            assertTrue(result.isGdprConsent());
            assertFalse(result.isMarketingConsent());
            assertTrue(result.isThirdPartySharingConsent());
            verify(genreMongoMapper, atLeastOnce()).toDomain(any());
        }

        @Test
        void testInvalidIdParsing() {
            dataModel.setId("invalid-id");
            when(readerRepository.findByUsername("john_doe")).thenReturn(Optional.of(domainDetails));

            ReaderDetails result = mapper.toDomain(dataModel);
            assertNotNull(result);
        }
    }
}