package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NameDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_WithValidName_ShouldSetName() {
            // Arrange
            String expectedName = "John Doe";

            // Act
            NameDataModel nameModel = new NameDataModel(expectedName);

            // Assert
            assertEquals(expectedName, nameModel.getName(),
                    "Constructor should correctly assign the provided name.");
        }

        @Test
        void defaultConstructor_ShouldInitializeNameAsNull() {
            // Arrange & Act
            NameDataModel nameModel = new NameDataModel();

            // Assert
            assertNull(nameModel.getName(),
                    "Default constructor should initialize name as null.");
        }

        @Test
        void setName_ShouldUpdateNameValue() {
            // Arrange
            NameDataModel nameModel = new NameDataModel();
            String newName = "Jane Smith";

            // Act
            nameModel.setName(newName);

            // Assert
            assertEquals(newName, nameModel.getName(),
                    "setName() should update the name value.");
        }

        @Test
        void getName_ShouldReturnCorrectValue() {
            // Arrange
            NameDataModel nameModel = new NameDataModel("Alice");

            // Act
            String result = nameModel.getName();

            // Assert
            assertEquals("Alice", result,
                    "getName() should return the correct name.");
        }

        @Test
        void toString_ShouldReturnNameValue() {
            // Arrange
            String expectedName = "Bob";
            NameDataModel nameModel = new NameDataModel(expectedName);

            // Act
            String result = nameModel.toString();

            // Assert
            assertEquals(expectedName, result,
                    "toString() should return the same string as the name value.");
        }

        @Test
        void setName_ShouldAcceptEmptyString() {
            // Arrange
            NameDataModel nameModel = new NameDataModel();

            // Act
            nameModel.setName("");

            // Assert
            assertEquals("", nameModel.getName(),
                    "setName() should allow an empty string value.");
        }

        @Test
        void multipleInstances_ShouldHaveIndependentState() {
            // Arrange
            NameDataModel nameModel1 = new NameDataModel("Alice");
            NameDataModel nameModel2 = new NameDataModel("Bob");

            // Act
            nameModel1.setName("Charlie");

            // Assert
            assertNotEquals(nameModel1.getName(), nameModel2.getName(),
                    "Each instance should maintain independent state.");
        }
    }
}