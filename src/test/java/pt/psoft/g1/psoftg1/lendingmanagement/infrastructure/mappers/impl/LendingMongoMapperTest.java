package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.mapping.MappingException;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LendingMongoMapperTest {

    private final LendingMongoMapper mapper = new LendingMongoMapper();

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testToDataModel_ValidLending_ReturnsCorrectDataModel() {
            // Arrange
            Genre genre = new Genre("Drama");
            List<Author> authors = List.of(new Author("John Doe", "New John", "photo/url"));
            Book book = new Book("9781234567897", "Livro Teste", "Descrição", genre, authors, "photo.png");
            ReaderDetails reader = new ReaderDetails();
            Lending lending = Lending.newBootstrappingLending(
                    book,
                    reader,
                    2025,
                    1,
                    LocalDate.of(2025, 1, 10),
                    LocalDate.of(2025, 1, 12),
                    2,
                    150
            );

            // Act
            LendingMongoDataModel dataModel = mapper.toDataModel(lending);

            // Assert
            assertNotNull(dataModel);
            assertEquals(lending.getLendingNumber(), dataModel.getLendingNumber());
            assertEquals(lending.getBook(), dataModel.getBook());
            assertEquals(lending.getReaderDetails(), dataModel.getReaderDetails());
            assertEquals(lending.getStartDate(), dataModel.getStartDate());
            assertEquals(lending.getLimitDate(), dataModel.getLimitDate());
            assertEquals(lending.getReturnedDate(), dataModel.getReturnedDate());
            assertEquals(lending.getFineValuePerDayInCents(), dataModel.getFineValuePerDayInCents());
        }

        @Test
        void testToDataModel_NullLending_ThrowsMappingException() {
            assertThrows(MappingException.class, () -> mapper.toDataModel(null));
        }

        @Test
        void testToDomainModel_ValidDataModel_ReturnsCorrectLending() {
            // Arrange
            Genre genre = new Genre("Drama");
            List<Author> authors = List.of(new Author("John Doe", "New John", "photo/url"));
            Book book = new Book("9781234567897", "Livro Teste", "Descrição", genre, authors, "photo.png");
            ReaderDetails reader = new ReaderDetails();

            LendingMongoDataModel dataModel = new LendingMongoDataModel();
            dataModel.setLendingNumber("2025/02");
            dataModel.setBook(book);
            dataModel.setReaderDetails(reader);
            dataModel.setStartDate(LocalDate.of(2025, 1, 5));
            dataModel.setLimitDate(LocalDate.of(2025, 1, 10));
            dataModel.setReturnedDate(LocalDate.of(2025, 1, 8));
            dataModel.setFineValuePerDayInCents(200);

            // Act
            Lending lending = mapper.toDomainModel(dataModel);

            // Assert
            assertNotNull(lending);
            assertEquals("2025/2", lending.getLendingNumber().toString());
            assertEquals(book, lending.getBook());
            assertEquals(reader, lending.getReaderDetails());
            assertEquals(LocalDate.of(2025, 1, 5), lending.getStartDate());
            assertEquals(LocalDate.of(2025, 1, 10), lending.getLimitDate());
            assertEquals(LocalDate.of(2025, 1, 8), lending.getReturnedDate());
            assertEquals(200, lending.getFineValuePerDayInCents());
        }

        @Test
        void testToDomainModel_NullDataModel_ThrowsMappingException() {
            assertThrows(MappingException.class, () -> mapper.toDomainModel(null));
        }

        @Test
        void testToDomainModel_InvalidLendingNumber_ThrowsMappingException() {
            LendingMongoDataModel dataModel = new LendingMongoDataModel();
            dataModel.setLendingNumber("INVALID");
            dataModel.setStartDate(LocalDate.of(2025, 1, 1));
            dataModel.setLimitDate(LocalDate.of(2025, 1, 2));

            assertThrows(MappingException.class, () -> mapper.toDomainModel(dataModel));
        }
    }
}