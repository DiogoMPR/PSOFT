package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.BirthDateSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.PhoneNumberSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.ReaderNumberSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.PhotoDataModel;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LendingSQLDataModelTest {

    // Métodos auxiliares para criar instâncias válidas
    private BookSQLDataModel createBook() {
        GenreSQLDataModel genre = new GenreSQLDataModel("GENRE_PK", "Fiction");
        AuthorSQLDataModel author = new AuthorSQLDataModel(
            "AUTH001",
            "Author Name",
            "Bio do autor",
            null,
            1L
        );
        return new BookSQLDataModel(
                "9783161484100",
                "Book Title",
                "Book Description",
                genre,
                List.of(author),
                "photo.jpg"
        );
    }

    private ReaderDetailsSQLDataModel createReader() {
        ReaderNumberSQLDataModel readerNumber = new ReaderNumberSQLDataModel("2024/1");
        ReaderSQLDataModel reader = ReaderSQLDataModel.newReader("username", "pass", "User Name");
        BirthDateSQLDataModel birthDate = new BirthDateSQLDataModel(2000, 1, 1);
        PhoneNumberSQLDataModel phone = new PhoneNumberSQLDataModel("912345678");
        PhotoDataModel photo = new PhotoDataModel("photo.jpg");
        return new ReaderDetailsSQLDataModel(
                readerNumber,
                reader,
                birthDate,
                phone,
                true,
                false,
                false,
                photo,
                Collections.emptyList()
        );
    }

    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            BookSQLDataModel book = createBook();
            ReaderDetailsSQLDataModel reader = createReader();
            int seq = 5;
            int duration = 10;
            int fine = 100;

            LendingSQLDataModel lending = new LendingSQLDataModel(book, reader, seq, duration, fine);

            assertNotNull(lending.getBook());
            assertNotNull(lending.getReaderDetails());
            assertNotNull(lending.getStartDate());
            assertNotNull(lending.getLimitDate());
            assertNull(lending.getReturnedDate());
            assertEquals(fine, lending.getFineValuePerDayInCents());
            assertTrue(lending.getDaysUntilReturn().isPresent());
            assertTrue(lending.getDaysOverdue().isEmpty());
        }

        @Test
        void testGetLendingNumber() {
            BookSQLDataModel book = createBook();
            ReaderDetailsSQLDataModel reader = createReader();
            LendingSQLDataModel lending = new LendingSQLDataModel(book, reader, 1, 7, 50);

            String lendingNumber = lending.getLendingNumber();
            assertNotNull(lendingNumber);
            assertTrue(lendingNumber.matches("\\d{4}/\\d+"));
        }

        @Test
        void testSetReturned_SetsReturnedDateAndCommentary() {
            BookSQLDataModel book = createBook();
            ReaderDetailsSQLDataModel reader = createReader();
            LendingSQLDataModel lending = new LendingSQLDataModel(book, reader, 2, 5, 10);

            long version = lending.getVersion();
            lending.setReturned(version, "Returned in good condition");

            assertNotNull(lending.getReturnedDate());
        }

        @Test
        void testSetReturned_ThrowsIfAlreadyReturned() {
            BookSQLDataModel book = createBook();
            ReaderDetailsSQLDataModel reader = createReader();
            LendingSQLDataModel lending = new LendingSQLDataModel(book, reader, 2, 5, 10);

            long version = lending.getVersion();
            lending.setReturned(version, "Returned");

            assertThrows(IllegalArgumentException.class, () -> lending.setReturned(version, "Returned again"));
        }

        @Test
        void testGetDaysDelayed_NoDelayIfReturnedOnTime() {
            BookSQLDataModel book = createBook();
            ReaderDetailsSQLDataModel reader = createReader();
            LendingSQLDataModel lending = new LendingSQLDataModel(book, reader, 2, 1, 10);

            // Simulate return on time
            long version = lending.getVersion();
            lending.setReturned(version, null);

            assertEquals(0, lending.getDaysDelayed());
        }

        @Test
        void testGetFineValueInCents_WhenOverdue() {
            BookSQLDataModel book = createBook();
            ReaderDetailsSQLDataModel reader = createReader();
            LendingSQLDataModel lending = new LendingSQLDataModel(book, reader, 2, -2, 100); // limitDate in the past

            Optional<Integer> fine = lending.getFineValueInCents();
            assertTrue(fine.isPresent());
            assertTrue(fine.get() > 0);
        }

        @Test
        void testProtectedDefaultConstructor() {
            // Não é possível testar diretamente pois o construtor é protected
            // Mas pode-se testar via reflexão se necessário, ou simplesmente garantir que não lança exceção
            assertDoesNotThrow(() -> {
                LendingSQLDataModel.class.getDeclaredConstructor().setAccessible(true);
                LendingSQLDataModel lending = LendingSQLDataModel.class.getDeclaredConstructor().newInstance();
                assertNull(lending.getBook());
                assertNull(lending.getReaderDetails());
            });
        }

        @Test
        void testNewBootstrappingLendingFactory() {
            BookSQLDataModel book = createBook();
            ReaderDetailsSQLDataModel reader = createReader();
            LocalDate startDate = LocalDate.now().minusDays(10);
            LocalDate returnedDate = LocalDate.now();
            int year = 2024;
            int seq = 7;
            int duration = 15;
            int fine = 200;

            LendingSQLDataModel lending = LendingSQLDataModel.newBootstrappingLending(
                    book, reader, year, seq, startDate, returnedDate, duration, fine
            );

            assertNotNull(lending);
            assertEquals(startDate, lending.getStartDate());
            assertEquals(returnedDate, lending.getReturnedDate());
            assertEquals(fine, lending.getFineValuePerDayInCents());
        }
    }
}
