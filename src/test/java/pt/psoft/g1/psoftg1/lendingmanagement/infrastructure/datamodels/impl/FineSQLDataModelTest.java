package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FineSQLDataModelTest {

    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            FineSQLDataModel fine = new FineSQLDataModel("PK1", 100, 500, "LENDPK", "2024/1");

            assertEquals("PK1", fine.getPk());
            assertEquals(100, fine.getFineValuePerDayInCents());
            assertEquals(500, fine.getCentsValue());
            assertEquals("LENDPK", fine.getLendingPk());
            assertEquals("2024/1", fine.getLendingNumber());
        }

        @Test
        void testDefaultConstructor() {
            FineSQLDataModel fine = new FineSQLDataModel();
            assertNull(fine.getPk());
            assertEquals(0, fine.getFineValuePerDayInCents());
            assertEquals(0, fine.getCentsValue());
            assertNull(fine.getLendingPk());
            assertNull(fine.getLendingNumber());
        }
    }
}
