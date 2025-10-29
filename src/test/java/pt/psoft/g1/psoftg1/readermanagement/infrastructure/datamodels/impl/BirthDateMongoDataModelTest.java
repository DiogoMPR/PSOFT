package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.BirthDateMongoDataModel;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for {@link pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.BirthDateMongoDataModel}.
 *
 * <p>These are opaque-box tests that verify the public behavior of the class
 * without inspecting internal implementation details.</p>
 */
class BirthDateMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that a BirthDateMongoDataModel instance is correctly initialized
         * when constructed with a specific LocalDate.
         */
        @Test
        void shouldInitializeBirthDateWithConstructor() {
            LocalDate expectedDate = LocalDate.of(2000, 1, 15);
            BirthDateMongoDataModel model = new BirthDateMongoDataModel(expectedDate);

            assertEquals(expectedDate, model.getBirthDate(), "Birth date should match the constructor parameter");
        }

        /**
         * Verifies that the default constructor initializes the birth date field to null.
         */
        @Test
        void shouldInitializeBirthDateToNullWithDefaultConstructor() {
            BirthDateMongoDataModel model = new BirthDateMongoDataModel();

            assertNull(model.getBirthDate(), "Birth date should be null by default");
        }

        /**
         * Verifies that the birth date field can be updated using the setter method.
         */
        @Test
        void shouldAllowSettingBirthDate() {
            BirthDateMongoDataModel model = new BirthDateMongoDataModel();
            LocalDate expectedDate = LocalDate.of(1999, 12, 31);
            model.setBirthDate(expectedDate);

            assertEquals(expectedDate, model.getBirthDate(), "Birth date should update after using setter");
        }

        /**
         * Verifies that a null value can be assigned to the birth date field.
         */
        @Test
        void shouldAllowSettingBirthDateToNull() {
            BirthDateMongoDataModel model = new BirthDateMongoDataModel(LocalDate.of(1990, 5, 20));
            model.setBirthDate(null);

            assertNull(model.getBirthDate(), "Birth date should be null after setting to null");
        }

        /**
         * Verifies that modifying a local reference to the LocalDate does not affect the stored birth date.
         */
        @Test
        void shouldMaintainImmutabilityForLocalDateReference() {
            LocalDate date = LocalDate.of(1985, 7, 10);
            BirthDateMongoDataModel model = new BirthDateMongoDataModel(date);

            LocalDate localRef = model.getBirthDate();
            localRef = localRef.plusDays(5); // Modify local variable reference

            assertEquals(LocalDate.of(1985, 7, 10), model.getBirthDate(),
                    "Modifying local reference should not affect internal birth date");
        }
    }
}