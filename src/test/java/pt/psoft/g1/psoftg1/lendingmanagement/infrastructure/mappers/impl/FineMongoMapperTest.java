package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.model.LendingNumber;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FineMongoMapperTest {

    private final FineMongoMapper mapper = new FineMongoMapper();

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testToDataModelMapsFineCorrectly() throws Exception {
            // Arrange
            Constructor<Lending> lendingConstructor = Lending.class.getDeclaredConstructor();
            lendingConstructor.setAccessible(true);
            Lending lending = lendingConstructor.newInstance();

            setPrivateField(lending, "lendingNumber", new LendingNumber("2025/01"));
            setPrivateField(lending, "startDate", LocalDate.of(2025, 1, 1));
            setPrivateField(lending, "limitDate", LocalDate.of(2025, 1, 10));
            setPrivateField(lending, "returnedDate", LocalDate.of(2025, 1, 12));

            Fine fine = new Fine(lending);

            // Act
            FineMongoDataModel dataModel = mapper.toDataModel(fine);

            // Assert
            assertNotNull(dataModel);
            assertEquals(0, getPrivateField(dataModel, "fineValuePerDayInCents"));
            assertEquals(0, getPrivateField(dataModel, "centsValue"));
            assertEquals("2025/1", getPrivateField(dataModel, "lendingId"));
        }

        @Test
        void testToDataModelWithNullFine() {
            assertNull(mapper.toDataModel(null));
        }

        @Test
        void testToDomainMapsDataModelCorrectly() throws Exception {
            FineMongoDataModel dataModel = new FineMongoDataModel(200, 5000, "2025/2");

            Constructor<Lending> lendingConstructor = Lending.class.getDeclaredConstructor();
            lendingConstructor.setAccessible(true);
            Lending lending = lendingConstructor.newInstance();

            LendingNumber lendingNumber = new LendingNumber("2025/2");

            setPrivateField(lending, "lendingNumber", lendingNumber);

            Fine fine = mapper.toDomain(dataModel, lending);

            assertNotNull(fine);
            assertEquals(200, fine.getFineValuePerDayInCents());
            assertEquals(5000, fine.getCentsValue());
            assertNotNull(fine.getLending());
            assertEquals("2025/2", fine.getLending().getLendingNumber().toString());
        }

        @Test
        void testToDomainWithNullDataModel() {
            assertNull(mapper.toDomain(null, null));
        }
    }


        // Helpers

        private Fine createFine(int finePerDay, int totalValue, String lendingNumber) throws Exception {
            Constructor<Fine> fineConstructor = Fine.class.getDeclaredConstructor();
            fineConstructor.setAccessible(true);
            Fine fine = fineConstructor.newInstance();

            setPrivateField(fine, "fineValuePerDayInCents", finePerDay);
            setPrivateField(fine, "centsValue", totalValue);

            if (lendingNumber != null) {
                Constructor<Lending> lendingConstructor = Lending.class.getDeclaredConstructor();
                lendingConstructor.setAccessible(true);
                Lending lending = lendingConstructor.newInstance();
                setPrivateField(lending, "lendingNumber", lendingNumber);
                fine.setLending(lending);
            }

            return fine;
        }

        private Object getPrivateField(Object target, String fieldName) throws Exception {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        }

        private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        }
    }