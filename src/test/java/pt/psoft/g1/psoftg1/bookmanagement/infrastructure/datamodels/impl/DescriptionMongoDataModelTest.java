package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class DescriptionMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructor_SetsDescriptionCorrectly() {
            DescriptionMongoDataModel description = new DescriptionMongoDataModel("A detailed software book.");
            assertNotNull(description);
            assertEquals("A detailed software book.", getFieldValue(description, "description"));
        }

        @Test
        void testProtectedDefaultConstructor_CreatesEmptyObject() throws Exception {
            Constructor<DescriptionMongoDataModel> constructor =
                    DescriptionMongoDataModel.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            DescriptionMongoDataModel description = constructor.newInstance();

            assertNotNull(description);
            assertNull(getFieldValue(description, "description"));
            assertNull(getFieldValue(description, "id"));
        }

        @Test
        void testPrivateSetDescription_UpdatesValue() throws Exception {
            DescriptionMongoDataModel description = new DescriptionMongoDataModel("Initial");
            Method method = DescriptionMongoDataModel.class.getDeclaredMethod("setDescription", String.class);
            method.setAccessible(true);
            method.invoke(description, "Updated description");

            assertEquals("Updated description", getFieldValue(description, "description"));
        }

        @Test
        void testGetDescription_ReturnsCorrectValue_WhenDescriptionIsSet() {
            DescriptionMongoDataModel description = new DescriptionMongoDataModel("Clean Architecture principles.");
            assertEquals("Clean Architecture principles.", description.getDescription());
        }

        @Test
        void testGetDescription_ReturnsNull_WhenDescriptionNotInitialized() throws Exception {
            Constructor<DescriptionMongoDataModel> constructor =
                    DescriptionMongoDataModel.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            DescriptionMongoDataModel description = constructor.newInstance();

            assertNull(description.getDescription());
        }

        @Test
        void testGetDescription_AfterSetDescriptionViaReflection_ReturnsUpdatedValue() throws Exception {
            DescriptionMongoDataModel description = new DescriptionMongoDataModel("Old desc");
            Method method = DescriptionMongoDataModel.class.getDeclaredMethod("setDescription", String.class);
            method.setAccessible(true);
            method.invoke(description, "New reflected description");

            assertEquals("New reflected description", description.getDescription());
        }
    }

    // Helper method to access private fields via reflection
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