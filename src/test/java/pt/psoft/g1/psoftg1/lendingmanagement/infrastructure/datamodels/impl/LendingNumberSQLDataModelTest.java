package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LendingNumberSQLDataModelTest {

    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorWithYearAndSequential() {
            int year = LocalDate.now().getYear();
            int seq = 10;
            LendingNumberSQLDataModel model = new LendingNumberSQLDataModel(year, seq);

            assertEquals(year + "/" + seq, model.toString());
        }

        @Test
        void testConstructorWithString_Valid() {
            String number = "2024/15";
            LendingNumberSQLDataModel model = new LendingNumberSQLDataModel(number);

            assertEquals(number, model.toString());
        }

        @Test
        void testConstructorWithString_InvalidFormat() {
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberSQLDataModel("2024-15"));
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberSQLDataModel("abcd/15"));
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberSQLDataModel(null));
        }

        @Test
        void testConstructorWithSequential() {
            int seq = 5;
            int year = LocalDate.now().getYear();
            LendingNumberSQLDataModel model = new LendingNumberSQLDataModel(seq);

            assertEquals(year + "/" + seq, model.toString());
        }

        @Test
        void testConstructorWithYearOutOfBounds() {
            int seq = 1;
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberSQLDataModel(1800, seq));
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberSQLDataModel(LocalDate.now().getYear() + 1, seq));
        }

        @Test
        void testConstructorWithNegativeSequential() {
            int year = LocalDate.now().getYear();
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberSQLDataModel(year, -1));
            assertThrows(IllegalArgumentException.class, () -> new LendingNumberSQLDataModel(-1));
        }

        @Test
        void testProtectedDefaultConstructor() {
            LendingNumberSQLDataModel model = new LendingNumberSQLDataModel();
            assertNull(model.toString());
        }
    }
}
