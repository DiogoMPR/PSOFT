package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LendingNumberRedisDataModelTest {

    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorWithValidValue() {
            LendingNumberRedisDataModel model = new LendingNumberRedisDataModel("2024/10");
            assertEquals("2024/10", model.toString());
        }

        @Test
        void testConstructorWithNullOrBlank() {
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberRedisDataModel(null));
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberRedisDataModel("   "));
        }

        @Test
        void testProtectedDefaultConstructor() {
            LendingNumberRedisDataModel model = new LendingNumberRedisDataModel();
            assertNull(model.getLendingNumber());
        }
    }
}
