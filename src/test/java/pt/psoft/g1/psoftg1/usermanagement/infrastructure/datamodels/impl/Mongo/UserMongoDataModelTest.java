package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {


        @Test
        void constructor_WithUsernamePasswordRole_ShouldInitializeFields() {
            Role role = new Role("ADMIN");
            UserMongoDataModel user = new UserMongoDataModel("john_doe", "securePass", role);

            assertEquals("john_doe", user.getUsername());
            assertEquals("securePass", user.getPassword());
            assertTrue(user.getAuthorities().contains(role));
            assertTrue(user.isEnabled());
            assertNull(user.getName());
        }

        @Test
        void constructor_WithName_ShouldSetAllFieldsCorrectly() {
            Role role = new Role("READER");
            NameDataModel name = new NameDataModel("John Doe");
            UserMongoDataModel user = new UserMongoDataModel("reader1", "pass123", name, role);

            assertEquals("reader1", user.getUsername());
            assertEquals("pass123", user.getPassword());
            assertEquals(name, user.getName());
            assertTrue(user.getAuthorities().contains(role));
        }

        @Test
        void defaultConstructor_ShouldCreateValidInstance() {
            UserMongoDataModel user = new UserMongoDataModel();
            assertNotNull(user);
            assertTrue(user.getAuthorities().isEmpty());
        }

        @Test
        void settersAndGetters_ShouldWorkForAuditFields() {
            UserMongoDataModel user = new UserMongoDataModel();
            LocalDateTime now = LocalDateTime.now();

            user.setCreatedAt(now);
            user.setModifiedAt(now.plusDays(1));
            user.setCreatedBy("admin");
            user.setModifiedBy("system");
            user.setEnabled(false);

            assertEquals("admin", user.getCreatedBy());
            assertEquals("system", user.getModifiedBy());
            assertEquals(now, user.getCreatedAt());
            assertEquals(now.plusDays(1), user.getModifiedAt());
            assertFalse(user.isEnabled());
        }

        @Test
        void authorities_ShouldBeMutableSet() {
            UserMongoDataModel user = new UserMongoDataModel();
            Role role1 = new Role("ADMIN");
            Role role2 = new Role("READER");

            user.getAuthorities().add(role1);
            user.getAuthorities().add(role2);

            assertEquals(2, user.getAuthorities().size());
            assertTrue(user.getAuthorities().contains(role1));
            assertTrue(user.getAuthorities().contains(role2));
        }

        @Test
        void versionAndId_ShouldBeSettable() {
            UserMongoDataModel user = new UserMongoDataModel();
            user.setId("abc123");
            user.setVersion(2L);

            assertEquals("abc123", user.getId());
            assertEquals(2L, user.getVersion());
        }
    }
}