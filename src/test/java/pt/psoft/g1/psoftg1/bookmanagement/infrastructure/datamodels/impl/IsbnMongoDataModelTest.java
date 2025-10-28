package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class IsbnMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void testConstructor_SetsIsbnCorrectly() {
            IsbnMongoDataModel isbnModel = new IsbnMongoDataModel("9783161484100");
            assertNotNull(isbnModel);
            assertEquals("9783161484100", getFieldValue(isbnModel, "isbn"));
        }

        @Test
        void testProtectedDefaultConstructor_CreatesEmptyObject() throws Exception {
            Constructor<IsbnMongoDataModel> constructor =
                    IsbnMongoDataModel.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            IsbnMongoDataModel isbnModel = constructor.newInstance();

            assertNotNull(isbnModel);
            assertNull(getFieldValue(isbnModel, "isbn"));
            assertNull(getFieldValue(isbnModel, "id"));
        }

        @Test
        void testPrivateSetIsbn_UpdatesValue() throws Exception {
            IsbnMongoDataModel isbnModel = new IsbnMongoDataModel("1111111111");

            Method method = IsbnMongoDataModel.class.getDeclaredMethod("setIsbn", String.class);
            method.setAccessible(true);
            method.invoke(isbnModel, "2222222222222");

            assertEquals("2222222222222", getFieldValue(isbnModel, "isbn"));
        }

        @Test
        void testGetIsbn_ReturnsCorrectValue_WhenIsbnIsSet() {
            IsbnMongoDataModel isbnModel = new IsbnMongoDataModel("9781234567897");
            assertEquals("9781234567897", isbnModel.getIsbn());
        }

        @Test
        void testGetIsbn_ReturnsNull_WhenIsbnNotInitialized() throws Exception {
            Constructor<IsbnMongoDataModel> constructor = IsbnMongoDataModel.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            IsbnMongoDataModel isbnModel = constructor.newInstance();

            assertNull(isbnModel.getIsbn());
        }

        @Test
        void testGetIsbn_AfterSetIsbnViaReflection_ReturnsUpdatedValue() throws Exception {
            IsbnMongoDataModel isbnModel = new IsbnMongoDataModel("0000000000000");

            Method method = IsbnMongoDataModel.class.getDeclaredMethod("setIsbn", String.class);
            method.setAccessible(true);
            method.invoke(isbnModel, "9999999999999");

            assertEquals("9999999999999", isbnModel.getIsbn());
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