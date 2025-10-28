package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.BirthDateMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.PhoneNumberMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderDetailsMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderNumberMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.ReaderMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderDetailsMongoDataModel}.
 *
 * <p>These are opaque-box tests that verify the public behavior of the class
 * without inspecting internal implementation details.</p>
 */
class ReaderDetailsMongoDataModelTest {

    private ReaderMongoDataModel reader;
    private ReaderNumberMongoDataModel readerNumber;
    private BirthDateMongoDataModel birthDate;
    private PhoneNumberMongoDataModel phoneNumber;
    private List<GenreMongoDataModel> interestList;

    @BeforeEach
    void setup() {
        Role role = new Role(Role.READER);
        reader = new ReaderMongoDataModel("john_doe", "securePass123", role);
        readerNumber = new ReaderNumberMongoDataModel("2025/001");
        birthDate = new BirthDateMongoDataModel(LocalDate.of(1995, 8, 12));
        phoneNumber = new PhoneNumberMongoDataModel("+351912345678");

        interestList = new ArrayList<>();
        interestList.add(new GenreMongoDataModel("Science Fiction"));
        interestList.add(new GenreMongoDataModel("Mystery"));
    }


    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testFullConstructorInitialization() {
            ReaderDetailsMongoDataModel details = new ReaderDetailsMongoDataModel(
                    "id123",
                    1L,
                    reader,
                    readerNumber,
                    birthDate,
                    phoneNumber,
                    true,
                    false,
                    true,
                    "photo/path.jpg",
                    interestList
            );

            assertEquals("id123", details.getId());
            assertEquals(1L, details.getVersion());
            assertEquals(reader, details.getReader());
            assertEquals(readerNumber, details.getReaderNumber());
            assertEquals(birthDate, details.getBirthDate());
            assertEquals(phoneNumber, details.getPhoneNumber());
            assertTrue(details.isGdprConsent());
            assertFalse(details.isMarketingConsent());
            assertTrue(details.isThirdPartySharingConsent());
            assertEquals("photo/path.jpg", details.getPhotoURI());
            assertEquals(2, details.getInterestList().size());
        }

        @Test
        void testConstructorWithNullInterestList() {
            ReaderDetailsMongoDataModel details = new ReaderDetailsMongoDataModel(
                    "id456",
                    2L,
                    reader,
                    readerNumber,
                    birthDate,
                    phoneNumber,
                    false,
                    true,
                    false,
                    "photo/none.jpg",
                    null
            );

            assertNotNull(details.getInterestList(), "Interest list should be initialized");
            assertTrue(details.getInterestList().isEmpty(), "Interest list should be empty");
        }

        @Test
        void testSettersAndGetters() {
            ReaderDetailsMongoDataModel details = new ReaderDetailsMongoDataModel();

            details.setId("id789");
            details.setVersion(3L);
            details.setReader(reader);
            details.setReaderNumber(readerNumber);
            details.setBirthDate(birthDate);
            details.setPhoneNumber(phoneNumber);
            details.setGdprConsent(true);
            details.setMarketingConsent(true);
            details.setThirdPartySharingConsent(false);
            details.setPhotoURI("img/photo.png");

            List<GenreMongoDataModel> newInterests = new ArrayList<>();
            newInterests.add(new GenreMongoDataModel("Drama"));
            details.setInterestList(newInterests);

            assertEquals("id789", details.getId());
            assertEquals(3L, details.getVersion());
            assertEquals(reader, details.getReader());
            assertEquals(readerNumber, details.getReaderNumber());
            assertEquals(birthDate, details.getBirthDate());
            assertEquals(phoneNumber, details.getPhoneNumber());
            assertTrue(details.isGdprConsent());
            assertTrue(details.isMarketingConsent());
            assertFalse(details.isThirdPartySharingConsent());
            assertEquals("img/photo.png", details.getPhotoURI());
            assertEquals(1, details.getInterestList().size());
        }
    }
}