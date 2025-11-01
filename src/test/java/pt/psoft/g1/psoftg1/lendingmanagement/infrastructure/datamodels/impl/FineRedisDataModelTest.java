package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FineRedisDataModelTest {

    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            FineRedisDataModel fine = new FineRedisDataModel("PK2", 200, 1000, "LENDPK2", "2024/2");

            assertEquals("PK2", fine.getPk());
            assertEquals(200, fine.getFineValuePerDayInCents());
            assertEquals(1000, fine.getCentsValue());
            assertEquals("LENDPK2", fine.getLendingPk());
            assertEquals("2024/2", fine.getLendingNumber());
        }

        @Test
        void testDefaultConstructor() {
            FineRedisDataModel fine = new FineRedisDataModel();
            assertNull(fine.getPk());
            assertEquals(0, fine.getFineValuePerDayInCents());
            assertEquals(0, fine.getCentsValue());
            assertNull(fine.getLendingPk());
            assertNull(fine.getLendingNumber());
        }
    }
}
