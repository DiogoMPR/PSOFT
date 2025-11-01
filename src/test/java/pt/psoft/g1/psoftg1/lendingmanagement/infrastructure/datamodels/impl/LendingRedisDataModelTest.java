package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderDetailsRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderNumberRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.EmailAddressRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.PhoneNumberRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.BirthDateRedisDataModel;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LendingRedisDataModelTest {

    // Métodos auxiliares para criar instâncias válidas
    private BookRedisDataModel createBook() {
        GenreRedisDataModel genre = new GenreRedisDataModel("GENRE_PK", "Fiction");
        // Usa o construtor público correto: AuthorRedisDataModel(String authorNumber, String name, String bio, String photoURI, Long version)
        AuthorRedisDataModel author = new AuthorRedisDataModel("AUTH001", "Author Name", "Bio do autor", null, 1L);
        return new BookRedisDataModel(
                "BOOK_PK",
                null, // IsbnRedisDataModel pode ser null se não for obrigatório
                null, // TitleRedisDataModel pode ser null se não for obrigatório
                null, // DescriptionRedisDataModel pode ser null se não for obrigatório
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
        void testConstructorAndGetters() {
            String pk = "LEND123";
            LendingNumberRedisDataModel lendingNumber = new LendingNumberRedisDataModel("2024/1");
            LocalDate start = LocalDate.now();
            LocalDate limit = start.plusDays(7);
            LocalDate returned = start.plusDays(10);
            int fine = 100;
            String commentary = "Returned late";
            BookRedisDataModel book = createBook();
            ReaderDetailsRedisDataModel reader = createReader();
            long version = 2L;

            LendingRedisDataModel lending = new LendingRedisDataModel(
                    pk, lendingNumber, start, limit, returned, fine, commentary, book, reader, version
            );

            assertEquals(pk, lending.getPk());
            assertEquals(lendingNumber, lending.getLendingNumber());
            assertEquals(start, lending.getStartDate());
            assertEquals(limit, lending.getLimitDate());
            assertEquals(returned, lending.getReturnedDate());
            assertEquals(fine, lending.getFineValuePerDayInCents());
            assertEquals(commentary, lending.getCommentary());
            assertEquals(book, lending.getBook());
            assertEquals(reader, lending.getReader());
            assertEquals(version, lending.getVersion());
        }

        @Test
        void testDefaultConstructor() {
            LendingRedisDataModel lending = new LendingRedisDataModel();
            assertNull(lending.getPk());
            assertNull(lending.getLendingNumber());
            assertNull(lending.getStartDate());
            assertNull(lending.getLimitDate());
            assertNull(lending.getReturnedDate());
            assertEquals(0, lending.getFineValuePerDayInCents());
            assertNull(lending.getCommentary());
            assertNull(lending.getBook());
            assertNull(lending.getReader());
            assertEquals(0, lending.getVersion());
        }

        @Test
        void testGetLendingNumberString() {
            LendingNumberRedisDataModel lendingNumber = new LendingNumberRedisDataModel("2024/99");
            LendingRedisDataModel lending = new LendingRedisDataModel();
            lending.setLendingNumber(lendingNumber);

            assertEquals("2024/99", lending.getLendingNumberString());

            lending.setLendingNumber(null);
            assertNull(lending.getLendingNumberString());
        }
    }
}
