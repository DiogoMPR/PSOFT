package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import static org.junit.jupiter.api.Assertions.*;

class LibrarianMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {


        @Test
        void constructor_ShouldSetFieldsCorrectly() {
            Role role = new Role("LIBRARIAN");
            LibrarianMongoDataModel librarian = new LibrarianMongoDataModel("libUser", "securePass", role);

            assertEquals("libUser", librarian.getUsername());
            assertEquals("securePass", librarian.getPassword());
        }

        @Test
        void defaultConstructor_ShouldCreateInstanceForMapping() {
            LibrarianMongoDataModel librarian = new LibrarianMongoDataModel();
            assertNotNull(librarian);
        }

        @Test
        void shouldInheritFromUserMongoDataModel() {
            assertTrue(UserMongoDataModel.class.isAssignableFrom(LibrarianMongoDataModel.class));
        }
    }
}