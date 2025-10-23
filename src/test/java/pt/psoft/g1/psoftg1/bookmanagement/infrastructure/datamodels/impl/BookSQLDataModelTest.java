package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Opaque-Box Tests (isolado)
 * SUT: BookSQLDataModel
 */
/*@DisplayName("BookSQLDataModel - Opaque-Box Tests (Isolado)")
class BookSQLDataModelTest {

    @Test
    @DisplayName("Should create data model with all main fields (genre null to keep isolation)")
    void testCreateWithAllFields() {
        // Arrange
        List<Long> authors = new ArrayList<>(List.of(10L, 20L));

        // Act
        BookSQLDataModel dm = new BookSQLDataModel(
                1L,
                "9782826012092",
                "Clean Code",
                "Biography",
                null,                 // genre kept null (isolated)
                authors,
                "photo.jpg",
                1L
        );

        // Assert
        assertEquals(1L, dm.getPk());
        assertEquals("9782826012092", dm.getIsbn());
        assertEquals("Clean Code", dm.getTitle());
        assertEquals("Biography", dm.getDescription());
        assertNull(dm.getGenre());                       // isolation
        assertEquals(List.of(10L, 20L), dm.getAuthorNumbers());
        assertEquals("photo.jpg", dm.getPhotoURI());
        assertEquals(1L, dm.getVersion());
    }

    @Test
    @DisplayName("Should create data model with null description and null photo")
    void testCreateWithNulls() {
        BookSQLDataModel dm = new BookSQLDataModel(
                2L, "0134685997", "Effective Java",
                null,               // description
                null,               // genre (isolated)
                List.of(),
                null,               // photo
                0L
        );

        assertEquals(2L, dm.getPk());
        assertEquals("0134685997", dm.getIsbn());
        assertEquals("Effective Java", dm.getTitle());
        assertNull(dm.getDescription());
        assertNull(dm.getGenre());                      // isolation
        assertNotNull(dm.getAuthorNumbers());
        assertTrue(dm.getAuthorNumbers().isEmpty());
        assertNull(dm.getPhotoURI());
        assertEquals(0L, dm.getVersion());
    }

    @Test
    @DisplayName("Should allow setters to update basic fields (without genre)")
    void testSettersUpdateFields() {
        BookSQLDataModel dm = new BookSQLDataModel();   // package-protected no-args

        dm.setPk(5L);
        dm.setIsbn("1111111111111");
        dm.setTitle("Title");
        dm.setDescription("Desc");
        dm.setAuthorNumbers(new ArrayList<>(List.of(1L, 2L, 3L)));
        dm.setPhotoURI("x.jpg");
        dm.setVersion(9L);

        assertEquals(5L, dm.getPk());
        assertEquals("1111111111111", dm.getIsbn());
        assertEquals("Title", dm.getTitle());
        assertEquals("Desc", dm.getDescription());
        assertEquals(List.of(1L, 2L, 3L), dm.getAuthorNumbers());
        assertEquals("x.jpg", dm.getPhotoURI());
        assertEquals(9L, dm.getVersion());
    }

    @Test
    @DisplayName("Should keep reference semantics on authorNumbers and allow mutation through getter")
    void testAuthorNumbersMutability() {
        List<Long> authors = new ArrayList<>(List.of(7L));
        BookSQLDataModel dm = new BookSQLDataModel(
                3L, "2222222222222", "T", null,
                null, authors, null, 0L
        );

        // external mutation on provided list
        authors.add(8L);
        assertEquals(List.of(7L, 8L), dm.getAuthorNumbers());

        // internal mutation through getter
        dm.getAuthorNumbers().add(9L);
        assertEquals(List.of(7L, 8L, 9L), dm.getAuthorNumbers());
    }

    @Test
    @DisplayName("Should handle long title and long description")
    void testLongTitleAndDescription() {
        String longTitle = "A".repeat(128);
        String longDesc = "B".repeat(4096);

        BookSQLDataModel dm = new BookSQLDataModel(
                4L, "3333333333333", longTitle, longDesc,
                null, List.of(), null, 0L
        );

        assertEquals(128, dm.getTitle().length());
        assertEquals(4096, dm.getDescription().length());
    }

    @Test
    @DisplayName("Should allow updating version")
    void testUpdateVersion() {
        BookSQLDataModel dm = new BookSQLDataModel(
                6L, "4444444444444", "T", null,
                null, List.of(), null, 1L
        );
        dm.setVersion(5L);
        assertEquals(5L, dm.getVersion());
    }
}*/
