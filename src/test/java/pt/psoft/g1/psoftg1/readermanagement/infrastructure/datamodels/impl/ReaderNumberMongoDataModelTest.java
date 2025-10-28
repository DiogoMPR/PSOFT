package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderNumberMongoDataModel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for {@link pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderNumberMongoDataModel}.
 *
 * <p>These are opaque-box tests that verify the public behavior of the class
 * without inspecting internal implementation details.</p>
 */
class ReaderNumberMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that a ReaderNumberMongoDataModel instance is correctly initialized
         * with a reader number provided via the constructor.
         */
        @Test
        void shouldInitializeReaderNumberWithConstructor() {
            ReaderNumberMongoDataModel model = new ReaderNumberMongoDataModel("2025/001");

            assertEquals("2025/001", model.getReaderNumber(),
                    "Reader number should match the constructor parameter");
        }

        /**
         * Verifies that the default constructor initializes the reader number field to null.
         */
        @Test
        void shouldInitializeReaderNumberToNullWithDefaultConstructor() {
            ReaderNumberMongoDataModel model = new ReaderNumberMongoDataModel();

            assertNull(model.getReaderNumber(), "Reader number should be null by default");
        }

        /**
         * Verifies that the reader number field can be updated using the setter method.
         */
        @Test
        void shouldAllowSettingReaderNumber() {
            ReaderNumberMongoDataModel model = new ReaderNumberMongoDataModel();
            model.setReaderNumber("2024/999");

            assertEquals("2024/999", model.getReaderNumber(),
                    "Reader number should update after using setter");
        }

        /**
         * Verifies that the reader number accepts valid formatted strings.
         */
        @Test
        void shouldAcceptValidFormattedReaderNumber() {
            String validFormat = "2023/1234";
            ReaderNumberMongoDataModel model = new ReaderNumberMongoDataModel(validFormat);

            assertEquals(validFormat, model.getReaderNumber(),
                    "Reader number should store valid formatted strings correctly");
        }

        /**
         * Verifies that modifying a local reference does not affect the internal state of the object.
         */
        @Test
        void shouldMaintainImmutabilityForReaderNumberReference() {
            ReaderNumberMongoDataModel model = new ReaderNumberMongoDataModel("2022/777");
            String localRef = model.getReaderNumber();
            localRef = "2021/555";

            assertEquals("2022/777", model.getReaderNumber(),
                    "Changing local variable should not affect internal state");
        }

        /**
         * Verifies that an empty string can be assigned to the reader number field.
         */
        @Test
        void shouldAllowEmptyReaderNumber() {
            ReaderNumberMongoDataModel model = new ReaderNumberMongoDataModel("");
            assertEquals("", model.getReaderNumber(), "Reader number should allow empty string values");
        }

        /**
         * Verifies that the reader number can be set to null after initialization.
         */
        @Test
        void shouldAllowSettingReaderNumberToNull() {
            ReaderNumberMongoDataModel model = new ReaderNumberMongoDataModel("2025/321");
            model.setReaderNumber(null);

            assertNull(model.getReaderNumber(), "Reader number should be settable to null");
        }
    }
}