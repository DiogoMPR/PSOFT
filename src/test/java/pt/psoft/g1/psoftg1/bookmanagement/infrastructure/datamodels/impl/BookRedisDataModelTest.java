package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Opaque-Box Tests (isolado)
 * SUT: BookRedisDataModel
 */
/*@DisplayName("BookRedisDataModel - Opaque-Box Tests (Isolado)")
class BookRedisDataModelTest {

    @Test
    @DisplayName("Should create Redis data model with all main fields (genre null to keep isolation)")
    void testCreateWithAllFields() {
        List<Long> authors = new ArrayList<>(List.of(10L, 20L));

        BookRedisDataModel dm = new BookRedisDataModel(
                1L,
                "9782826012092",
                "Clean Code",
                "Biography",
                null,               // genre kept null (isolated)
                authors,
                "photo.jpg",
                1L
        );

        assertEquals(1L, dm.getPk());
        assertEquals("9782826012092", dm.getIsbn());
        assertEquals("Clean Code", dm.getTitle());
        assertEquals("Biography", dm.getDescription());
        assertNotNull(dm.getAuthorNumbers());
        assertEquals(List.of(10L, 20L), dm.getAuthorNumbers());
        assertEquals("photo.jpg", dm.getPhotoURI());
        assertEquals(1L, dm.getVersion());
    }

    @Test
    @DisplayName("Should create with null description and null photo")
    void testCreateWithNulls() {
        BookRedisDataModel dm = new BookRedisDataModel(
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
        assertNotNull(dm.getAuthorNumbers());
        assertTrue(dm.getAuthorNumbers().isEmpty());
        assertNull(dm.getPhotoURI());
        assertEquals(0L, dm.getVersion());
    }

    @Test
    @DisplayName("Should allow setters to update fields (without touching genre)")
    void testSettersUpdateFields() {
        BookRedisDataModel dm = new BookRedisDataModel(); // package-protected no-args

        dm.setPk(9L);
        dm.setIsbn("1111111111111");
        dm.setTitle("Title");
        dm.setDescription("Desc");
        dm.setAuthorNumbers(new ArrayList<>(List.of(1L, 2L, 3L)));
        dm.setPhotoURI("x.jpg");
        dm.setVersion(11L);

        assertEquals(9L, dm.getPk());
        assertEquals("1111111111111", dm.getIsbn());
        assertEquals("Title", dm.getTitle());
        assertEquals("Desc", dm.getDescription());
        assertEquals(List.of(1L, 2L, 3L), dm.getAuthorNumbers());
        assertEquals("x.jpg", dm.getPhotoURI());
        assertEquals(11L, dm.getVersion());
    }

    @Test
    @DisplayName("Should keep reference semantics on authorNumbers and allow mutation through getter")
    void testAuthorNumbersMutability() {
        List<Long> authors = new ArrayList<>(List.of(7L));
        BookRedisDataModel dm = new BookRedisDataModel(
                3L, "2222222222222", "T", null,
                null, authors, null, 0L
        );

        authors.add(8L);
        assertEquals(List.of(7L, 8L), dm.getAuthorNumbers());

        dm.getAuthorNumbers().add(9L);
        assertEquals(List.of(7L, 8L, 9L), dm.getAuthorNumbers());
    }

    @Test
    @DisplayName("Should handle unicode in title/description")
    void testUnicode() {
        BookRedisDataModel dm = new BookRedisDataModel(
                4L, "3333333333333", "Título 📚", "Descrição ç ã",
                null, List.of(), null, 0L
        );

        assertTrue(dm.getTitle().contains("📚"));
        assertTrue(dm.getDescription().contains("ç"));
    }

    @Test
    @DisplayName("Should allow updating version")
    void testUpdateVersion() {
        BookRedisDataModel dm = new BookRedisDataModel(
                6L, "4444444444444", "T", null,
                null, List.of(), null, 1L
        );
        dm.setVersion(5L);
        assertEquals(5L, dm.getVersion());
    }
}*/
