package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForbiddenNameDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_WithForbiddenName_ShouldSetForbiddenName() {
            // Arrange
            String name = "bannedWord";

            // Act
            ForbiddenNameDataModel model = new ForbiddenNameDataModel(name);

            // Assert
            assertEquals(name, model.getForbiddenName(), "Constructor should correctly assign the forbidden name.");
        }

        @Test
        void defaultConstructor_ShouldInitializeFieldsAsNull() {
            // Arrange & Act
            ForbiddenNameDataModel model = new ForbiddenNameDataModel();

            // Assert
            assertNull(model.getId(), "Default constructor should initialize id as null.");
            assertNull(model.getForbiddenName(), "Default constructor should initialize forbiddenName as null.");
        }

        @Test
        void setForbiddenName_ShouldUpdateValue() {
            // Arrange
            ForbiddenNameDataModel model = new ForbiddenNameDataModel();
            String expectedName = "restrictedWord";

            // Act
            model.setForbiddenName(expectedName);

            // Assert
            assertEquals(expectedName, model.getForbiddenName(), "setForbiddenName() should update the forbidden name value.");
        }

        @Test
        void getId_ShouldReturnNullWhenNotPersisted() {
            // Arrange
            ForbiddenNameDataModel model = new ForbiddenNameDataModel("prohibitedTerm");

            // Act
            ObjectId result = model.getId();

            // Assert
            assertNull(result, "getId() should return null before persistence assigns an ID.");
        }

        @Test
        void setForbiddenName_ShouldAllowEmptyString() {
            // Arrange
            ForbiddenNameDataModel model = new ForbiddenNameDataModel();

            // Act
            model.setForbiddenName("");

            // Assert
            assertEquals("", model.getForbiddenName(), "setForbiddenName() should allow an empty string.");
        }

        @Test
        void multipleInstances_ShouldHaveIndependentState() {
            // Arrange
            ForbiddenNameDataModel model1 = new ForbiddenNameDataModel("word1");
            ForbiddenNameDataModel model2 = new ForbiddenNameDataModel("word2");

            // Act
            model1.setForbiddenName("updatedWord1");

            // Assert
            assertNotEquals(model1.getForbiddenName(), model2.getForbiddenName(),
                    "Each ForbiddenNameDataModel instance should maintain independent state.");
        }
    }
}