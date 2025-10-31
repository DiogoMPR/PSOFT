package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookRedisMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.BirthDateRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.EmailAddressRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.PhoneNumberRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderDetailsRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderNumberRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl.ReaderDetailsRedisMapper;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LendingRedisMapperTest {

    private BookRedisMapper bookRedisMapper;
    private ReaderDetailsRedisMapper readerRedisMapper;
    private LendingRedisMapper mapper;

    @BeforeEach
    void setup() {
        bookRedisMapper = mock(BookRedisMapper.class);
        readerRedisMapper = mock(ReaderDetailsRedisMapper.class);
        mapper = new LendingRedisMapper(bookRedisMapper, readerRedisMapper);
    }

    private BookRedisDataModel createBook() {
        GenreRedisDataModel genre = new GenreRedisDataModel("GENRE_PK", "Fiction");
        AuthorRedisDataModel author = new AuthorRedisDataModel("AUTH001", "Author Name", "Bio do autor", null, 1L);
        return new BookRedisDataModel(
                "BOOK_PK",
                null,
                null,
                null,
                genre,
                List.of(author),
                "photo.jpg",
                1L
        );
    }

    private ReaderDetailsRedisDataModel createReader() {
        ReaderNumberRedisDataModel readerNumber = new ReaderNumberRedisDataModel("2024/1");
        EmailAddressRedisDataModel email = new EmailAddressRedisDataModel("email@email.com");
        PhoneNumberRedisDataModel phone = new PhoneNumberRedisDataModel("912345678");
        BirthDateRedisDataModel birthDate = new BirthDateRedisDataModel(2000, 1, 1);
        return new ReaderDetailsRedisDataModel(
                "READER_PK",
                readerNumber,
                "User Name",
                email,
                phone,
                "photo.jpg",
                1L,
                birthDate,
                List.of("Fiction")
        );
    }

    @Nested
    class OpaqueBoxTests {

        @Test
        void testToDataModel_WithValidLending_ReturnsCorrectDataModel() {
            // Arrange
            Lending lending = mock(Lending.class);
            when(lending.getPk()).thenReturn("LENDPK");
            when(lending.getLendingNumber()).thenReturn("2024/1");
            when(lending.getStartDate()).thenReturn(LocalDate.of(2024, 1, 1));
            when(lending.getLimitDate()).thenReturn(LocalDate.of(2024, 1, 8));
            when(lending.getReturnedDate()).thenReturn(LocalDate.of(2024, 1, 10));
            when(lending.getFineValuePerDayInCents()).thenReturn(100);
            when(lending.getVersion()).thenReturn(2L);

            BookRedisDataModel book = createBook();
            ReaderDetailsRedisDataModel reader = createReader();

            when(bookRedisMapper.toDataModel(any())).thenReturn(book);
            when(readerRedisMapper.toDataModel(any())).thenReturn(reader);

            // Act
            LendingRedisDataModel dataModel = mapper.toDataModel(lending);

            // Assert
            assertNotNull(dataModel);
            assertNull(dataModel.getPk());
            assertEquals("2024/1", dataModel.getLendingNumberString());
            assertEquals(LocalDate.of(2024, 1, 1), dataModel.getStartDate());
            assertEquals(LocalDate.of(2024, 1, 8), dataModel.getLimitDate());
            assertEquals(LocalDate.of(2024, 1, 10), dataModel.getReturnedDate());
            assertEquals(100, dataModel.getFineValuePerDayInCents());
            assertEquals(book, dataModel.getBook());
            assertEquals(reader, dataModel.getReader());
            assertEquals(0L, dataModel.getVersion());
        }

        @Test
        void testToDataModel_WithNullLending_ReturnsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toDataModel(null));
        }
    }
}
