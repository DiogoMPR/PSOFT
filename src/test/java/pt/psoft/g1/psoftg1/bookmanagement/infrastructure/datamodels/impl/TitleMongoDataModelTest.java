package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

class TitleMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructor_SetsTitleCorrectly() {
            TitleMongoDataModel titleModel = new TitleMongoDataModel("Clean Code");
            assertNotNull(titleModel);
            assertEquals("Clean Code", getFieldValue(titleModel, "title"));
        }

        @Test
        void testProtectedDefaultConstructor_CreatesEmptyObject() throws Exception {
            Constructor<TitleMongoDataModel> constructor =
                    TitleMongoDataModel.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            TitleMongoDataModel titleModel = constructor.newInstance();

            assertNotNull(titleModel);
            assertNull(getFieldValue(titleModel, "title"));
            assertNull(getFieldValue(titleModel, "id"));
        }

        @Test
        void testGetTitle_ReturnsCorrectTitle_WhenTitleIsSet() {
            TitleMongoDataModel title = new TitleMongoDataModel("Effective Java");
            BookMongoDataModel book = new BookMongoDataModel();
            book.setTitle(title);

            assertEquals(title, book.getTitle());
            assertEquals("Effective Java", book.getTitle().getTitle());
        }

        @Test
        void testGetTitle_ReturnsNull_WhenTitleNotSet() {
            BookMongoDataModel book = new BookMongoDataModel();

            assertNull(book.getTitle());
        }

        @Test
        void testGetTitle_AfterSettingNewTitle_UpdatesCorrectly() {
            TitleMongoDataModel firstTitle = new TitleMongoDataModel("Old Title");
            TitleMongoDataModel newTitle = new TitleMongoDataModel("New Title");

            BookMongoDataModel book = new BookMongoDataModel();
            book.setTitle(firstTitle);
            assertEquals("Old Title", book.getTitle().getTitle());

            book.setTitle(newTitle);
            assertEquals("New Title", book.getTitle().getTitle());
            assertNotEquals(firstTitle, book.getTitle());
        }
    }

    private Object getFieldValue(Object obj, String fieldName) {
        try {
            var field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            fail("Failed to access field " + fieldName + ": " + e.getMessage());
            return null;
        }
    }
}