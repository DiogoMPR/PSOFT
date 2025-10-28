package pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.UserMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;
import pt.psoft.g1.psoftg1.usermanagement.model.User;

import static org.junit.jupiter.api.Assertions.*;

class UserMongoMapperTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        private final UserMongoMapper mapper = new UserMongoMapper();

        @Test
        void toModel_ShouldReturnNull_WhenEntityIsNull() {
            assertNull(mapper.toModel(null));
        }

        @Test
        void toModel_ShouldMapBasicFieldsCorrectly() {
            Role role = new Role("ADMIN");
            UserMongoDataModel entity = new UserMongoDataModel("john", "Pa!12345", role);
            entity.setEnabled(true);

            User model = mapper.toModel(entity);

            assertNotNull(model);
            assertEquals("john", model.getUsername());
            assertTrue(model.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ADMIN")));
            assertTrue(model.isEnabled());
        }

        @Test
        void toModel_ShouldHandleNameMapping() {
            Role role = new Role("USER");
            NameDataModel name = new NameDataModel("John Doe");
            UserMongoDataModel entity = new UserMongoDataModel("johnny", "Pa!12345", name, role);

            User model = mapper.toModel(entity);

            assertNotNull(model.getName());
            assertEquals("John Doe", model.getName().getName());
        }

        @Test
        void toModel_ShouldHandleNullAuthorities() {
            UserMongoDataModel entity = new UserMongoDataModel("user", "Pa!12345", (Role) null);
            entity.getAuthorities().clear(); // simulate null-like behavior

            User model = mapper.toModel(entity);

            assertNotNull(model);
            assertTrue(model.getAuthorities().isEmpty());
        }

        @Test
        void toEntity_ShouldReturnNull_WhenModelIsNull() {
            assertNull(mapper.toEntity(null));
        }

        @Test
        void toEntity_ShouldMapBasicFieldsCorrectly() {
            User model = new User("alice", "Pa!12345");
            model.addAuthority(new Role("ADMIN"));
            model.setEnabled(false);

            UserMongoDataModel entity = mapper.toEntity(model);

            assertNotNull(entity);
            assertEquals("alice", entity.getUsername());
            assertTrue(entity.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("ADMIN")));
            assertFalse(entity.isEnabled());
        }

        @Test
        void toEntity_ShouldHandleNameMapping() {
            User model = new User("bob", "Pa!12345");
            model.setName("Bob Marley");

            UserMongoDataModel entity = mapper.toEntity(model);

            assertNotNull(entity.getName());
            assertEquals("Bob Marley", entity.getName().getName());
        }

        @Test
        void toEntity_ShouldAssignDefaultRole_WhenNoAuthoritiesExist() {
            User model = new User("defaultUser", "Pa!12345");

            UserMongoDataModel entity = mapper.toEntity(model);

            assertNotNull(entity);
            assertTrue(entity.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("USER")));
        }

        @Test
        void toEntity_ShouldPreserveEnabledStatus() {
            User model = new User("disabledUser", "Pa!12345");
            model.setEnabled(false);

            UserMongoDataModel entity = mapper.toEntity(model);

            assertFalse(entity.isEnabled());
        }
    }
}