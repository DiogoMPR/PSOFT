package pt.psoft.g1.psoftg1.bookmanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class BookCountDTOTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldCreateUsingAllArgsConstructor() {
            Book mockBook = mock(Book.class);
            BookCountDTO dto = new BookCountDTO(mockBook, 5L);

            assertEquals(mockBook, dto.getBook());
            assertEquals(5L, dto.getLendingCount());
        }

        @Test
        void shouldCreateUsingNoArgsConstructorAndSetters() {
            BookCountDTO dto = new BookCountDTO();
            Book mockBook = mock(Book.class);

            dto.setBook(mockBook);
            dto.setLendingCount(10L);

            assertEquals(mockBook, dto.getBook());
            assertEquals(10L, dto.getLendingCount());
        }

        @Test
        void shouldVerifyEqualsHashCodeAndToString() {
            Book mockBook = mock(Book.class);
            BookCountDTO dto1 = new BookCountDTO(mockBook, 3L);
            BookCountDTO dto2 = new BookCountDTO(mockBook, 3L);

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
            assertTrue(dto1.toString().contains("lendingCount=3"));
        }

        @Test
        void shouldHandleNullBook() {
            BookCountDTO dto = new BookCountDTO(null, 7L);
            assertNull(dto.getBook());
            assertEquals(7L, dto.getLendingCount());
        }
    }
}