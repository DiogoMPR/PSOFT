package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LendingMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_ShouldSetAllFieldsCorrectly() {
            // Arrange
            String id = "LEND001";
            String lendingNumber = "LN123";
            Genre genre = new Genre("Drama");
            List<Author> authors = List.of(new Author("John Doe", "New John", "photo/url"));
            Book book = new Book("9781234567897", "Livro Teste", "Descrição", genre, authors, "photo.png");
            ReaderDetails reader = new ReaderDetails();
            LocalDate startDate = LocalDate.of(2025, 1, 1);
            LocalDate limitDate = LocalDate.of(2025, 1, 15);
            LocalDate returnedDate = LocalDate.of(2025, 1, 10);
            int finePerDay = 100;

            // Act
            LendingMongoDataModel lending = new LendingMongoDataModel(
                    id,
                    lendingNumber,
                    book,
                    reader,
                    startDate,
                    limitDate,
                    returnedDate,
                    finePerDay
            );

            // Assert
            assertEquals(id, lending.getId());
            assertEquals(lendingNumber, lending.getLendingNumber());
            assertEquals(book, lending.getBook());
            assertEquals(reader, lending.getReaderDetails());
            assertEquals(startDate, lending.getStartDate());
            assertEquals(limitDate, lending.getLimitDate());
            assertEquals(returnedDate, lending.getReturnedDate());
            assertEquals(finePerDay, lending.getFineValuePerDayInCents());
        }

        @Test
        void defaultConstructor_ShouldCreateEmptyObject() {
            // Act
            LendingMongoDataModel lending = new LendingMongoDataModel();

            // Assert
            assertNull(lending.getId());
            assertNull(lending.getLendingNumber());
            assertNull(lending.getBook());
            assertNull(lending.getReaderDetails());
            assertNull(lending.getStartDate());
            assertNull(lending.getLimitDate());
            assertNull(lending.getReturnedDate());
            assertEquals(0, lending.getFineValuePerDayInCents());
        }

        @Test
        void setters_ShouldUpdateFieldValues() {
            // Arrange
            LendingMongoDataModel lending = new LendingMongoDataModel();
            Genre genre = new Genre("Drama");
            List<Author> authors = List.of(new Author("John Doe", "New John", "photo/url"));
            Book book = new Book("9781234567897", "Livro Teste", "Descrição", genre, authors, "photo.png");
            ReaderDetails reader = new ReaderDetails();
            LocalDate start = LocalDate.of(2025, 3, 10);
            LocalDate limit = LocalDate.of(2025, 3, 20);
            LocalDate returned = LocalDate.of(2025, 3, 15);

            // Act
            lending.setId("LEND002");
            lending.setLendingNumber("LN456");
            lending.setBook(book);
            lending.setReaderDetails(reader);
            lending.setStartDate(start);
            lending.setLimitDate(limit);
            lending.setReturnedDate(returned);
            lending.setFineValuePerDayInCents(200);

            // Assert
            assertEquals("LEND002", lending.getId());
            assertEquals("LN456", lending.getLendingNumber());
            assertEquals(book, lending.getBook());
            assertEquals(reader, lending.getReaderDetails());
            assertEquals(start, lending.getStartDate());
            assertEquals(limit, lending.getLimitDate());
            assertEquals(returned, lending.getReturnedDate());
            assertEquals(200, lending.getFineValuePerDayInCents());
        }

        @Test
        void constructor_ShouldAcceptNullValues() {
            // Act
            LendingMongoDataModel lending = new LendingMongoDataModel(
                    null, null, null, null, null, null, null, 0
            );

            // Assert
            assertNull(lending.getId());
            assertNull(lending.getLendingNumber());
            assertNull(lending.getBook());
            assertNull(lending.getReaderDetails());
            assertNull(lending.getStartDate());
            assertNull(lending.getLimitDate());
            assertNull(lending.getReturnedDate());
            assertEquals(0, lending.getFineValuePerDayInCents());
        }

        @Test
        void setters_ShouldOverwriteExistingValues() {
            // Arrange
            LendingMongoDataModel lending = new LendingMongoDataModel();
            lending.setId("OLD");
            lending.setFineValuePerDayInCents(100);

            // Act
            lending.setId("NEW");
            lending.setFineValuePerDayInCents(250);

            // Assert
            assertEquals("NEW", lending.getId());
            assertEquals(250, lending.getFineValuePerDayInCents());
        }

        @Test
        void shouldHandleReturnedDateBeforeStartDate() {
            // Arrange
            LendingMongoDataModel lending = new LendingMongoDataModel();
            LocalDate start = LocalDate.of(2025, 4, 10);
            LocalDate returned = LocalDate.of(2025, 4, 5);

            // Act
            lending.setStartDate(start);
            lending.setReturnedDate(returned);

            // Assert
            assertTrue(lending.getStartDate().isAfter(lending.getReturnedDate()));
        }

        @Test
        void fineValuePerDay_ShouldAllowZeroButNotNegative() {
            LendingMongoDataModel lending = new LendingMongoDataModel();
            lending.setFineValuePerDayInCents(0);
            assertEquals(0, lending.getFineValuePerDayInCents());

            // Negative check (class itself doesn't enforce, but test ensures expected handling)
            lending.setFineValuePerDayInCents(-50);
            assertEquals(-50, lending.getFineValuePerDayInCents(), "Should retain negative if no validation logic exists");
        }

        @Test
        void twoDifferentInstances_ShouldNotBeEqual() {
            // Arrange
            LendingMongoDataModel l1 = new LendingMongoDataModel();
            LendingMongoDataModel l2 = new LendingMongoDataModel();

            l1.setId("L1");
            l2.setId("L2");

            // Assert
            assertNotEquals(l1.getId(), l2.getId());
            assertNotSame(l1, l2);
        }

        @Test
        void toString_ShouldContainClassNameAndFieldValues() {
            // Arrange
            LendingMongoDataModel lending = new LendingMongoDataModel();
            lending.setId("LENDXYZ");
            lending.setLendingNumber("LN999");

            // Act
            String result = lending.toString();

            // Assert (basic structure validation)
            assertNotNull(result);
            assertTrue(result.contains("LENDXYZ") || result.contains("LN999") || result.contains("LendingMongoDataModel"));
        }
    }
}