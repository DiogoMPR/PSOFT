package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MongoDB's data model representation of {@link pt.psoft.g1.psoftg1.lendingmanagement.model.Fine}.
 * This class defines how a fine is stored in the MongoDB collection,
 * including its daily fine rate, total fine value in cents,
 * and the associated lending reference.
 * Used internally by the persistence layer.
 */
class FineMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_ShouldSetAllFieldsCorrectly() throws Exception {
            // Arrange
            int finePerDay = 150;
            int totalFine = 900;
            String lendingId = "LEND123";

            // Act
            FineMongoDataModel fine = new FineMongoDataModel(finePerDay, totalFine, lendingId);

            // Assert
            assertEquals(finePerDay, getFieldValue(fine, "fineValuePerDayInCents"));
            assertEquals(totalFine, getFieldValue(fine, "centsValue"));
            assertEquals(lendingId, getFieldValue(fine, "lendingId"));
            assertNull(getFieldValue(fine, "id")); // ainda não atribuído pelo MongoDB
        }

        @Test
        void constructor_ShouldAllowZeroValues() throws Exception {
            FineMongoDataModel fine = new FineMongoDataModel(0, 0, "LEND_ZERO");

            assertEquals(0, getFieldValue(fine, "fineValuePerDayInCents"));
            assertEquals(0, getFieldValue(fine, "centsValue"));
            assertEquals("LEND_ZERO", getFieldValue(fine, "lendingId"));
        }

        @Test
        void constructor_ShouldHandleLargeValues() throws Exception {
            FineMongoDataModel fine = new FineMongoDataModel(Integer.MAX_VALUE, Integer.MAX_VALUE, "LEND_BIG");

            assertEquals(Integer.MAX_VALUE, getFieldValue(fine, "fineValuePerDayInCents"));
            assertEquals(Integer.MAX_VALUE, getFieldValue(fine, "centsValue"));
            assertEquals("LEND_BIG", getFieldValue(fine, "lendingId"));
        }

        @Test
        void constructor_ShouldAcceptNullLendingId() throws Exception {
            FineMongoDataModel fine = new FineMongoDataModel(100, 200, null);

            assertEquals(100, getFieldValue(fine, "fineValuePerDayInCents"));
            assertEquals(200, getFieldValue(fine, "centsValue"));
            assertNull(getFieldValue(fine, "lendingId"));
        }

        private Object getFieldValue(Object obj, String fieldName) throws Exception {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        }
    }
}