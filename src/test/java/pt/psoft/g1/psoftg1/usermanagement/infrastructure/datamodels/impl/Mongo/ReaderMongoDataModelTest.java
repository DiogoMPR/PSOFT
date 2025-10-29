package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import static org.junit.jupiter.api.Assertions.*;

class ReaderMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_ShouldSetFieldsCorrectly() {
            Role role = new Role("READER");
            ReaderMongoDataModel reader = new ReaderMongoDataModel("john_doe", "securePass", role);

            assertEquals("john_doe", reader.getUsername());
            assertEquals("securePass", reader.getPassword());
        }

        @Test
        void defaultConstructor_ShouldCreateInstanceForMapping() {
            ReaderMongoDataModel reader = new ReaderMongoDataModel();
            assertNotNull(reader);
        }

        @Test
        void shouldInheritFromUserMongoDataModel() {
            assertTrue(UserMongoDataModel.class.isAssignableFrom(ReaderMongoDataModel.class));
        }
    }
}