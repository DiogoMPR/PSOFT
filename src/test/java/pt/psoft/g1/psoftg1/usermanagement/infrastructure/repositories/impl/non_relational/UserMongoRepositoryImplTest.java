package pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.UserMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserMongoMapper;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.services.SearchUsersQuery;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserMongoRepositoryImplTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        private SpringDataMongoUserRepository mongoRepo;
        private UserMongoMapper mapper;
        private UserMongoRepositoryImpl repository;

        @BeforeEach
        void setUp() {
            mongoRepo = mock(SpringDataMongoUserRepository.class);
            mapper = mock(UserMongoMapper.class);
            repository = new UserMongoRepositoryImpl(mongoRepo, mapper);
        }

        @Test
        void save_ShouldMapAndPersistEntity() {
            User user = new User("john", "Pa!12345");
            UserMongoDataModel dataModel = new UserMongoDataModel("john", "Pa!12345", new Role("USER"));
            UserMongoDataModel savedData = new UserMongoDataModel("john", "Pa!12345", new Role("USER"));
            User mappedBack = new User("john", "Pa!12345");

            when(mapper.toEntity(user)).thenReturn(dataModel);
            when(mongoRepo.save(dataModel)).thenReturn(savedData);
            when(mapper.toModel(savedData)).thenReturn(mappedBack);

            User result = repository.save(user);

            assertEquals(mappedBack, result);
            verify(mapper).toEntity(user);
            verify(mapper).toModel(savedData);
            verify(mongoRepo).save(dataModel);
        }

        @Test
        void findById_ShouldReturnMappedUser_WhenFound() {
            String id = "123";
            UserMongoDataModel dataModel = new UserMongoDataModel("john", "Pa!12345", new Role("USER"));
            User expectedUser = new User("john", "Pa!12345");

            when(mongoRepo.findById(id)).thenReturn(Optional.of(dataModel));
            when(mapper.toModel(dataModel)).thenReturn(expectedUser);

            Optional<User> result = repository.findById(id);

            assertTrue(result.isPresent());
            assertEquals(expectedUser, result.get());
        }

        @Test
        void findById_ShouldReturnEmpty_WhenNotFound() {
            when(mongoRepo.findById("unknown")).thenReturn(Optional.empty());
            Optional<User> result = repository.findById("unknown");
            assertTrue(result.isEmpty());
        }

        @Test
        void getById_ShouldReturnMappedUser() {
            String id = "id42";
            UserMongoDataModel data = new UserMongoDataModel("bob", "Pa!12345", new Role("ADMIN"));
            User expected = new User("bob", "Pa!12345");

            when(mongoRepo.getById(id)).thenReturn(data);
            when(mapper.toModel(data)).thenReturn(expected);

            User result = repository.getById(id);

            assertEquals(expected, result);
            verify(mapper).toModel(data);
        }

        @Test
        void findByUsername_ShouldReturnMappedUser() {
            UserMongoDataModel data = new UserMongoDataModel("alice", "Pa!12345", new Role("USER"));
            User expected = new User("alice", "Pa!12345");

            when(mongoRepo.findByUsername("alice")).thenReturn(Optional.of(data));
            when(mapper.toModel(data)).thenReturn(expected);

            Optional<User> result = repository.findByUsername("alice");

            assertTrue(result.isPresent());
            assertEquals("alice", result.get().getUsername());
        }

        @Test
        void findByNameName_ShouldMapAllResults() {
            UserMongoDataModel u1 = new UserMongoDataModel("u1", "Pa!12345", new Role("R1"));
            UserMongoDataModel u2 = new UserMongoDataModel("u2", "Pa!12345", new Role("R2"));
            when(mongoRepo.findByNameName("John")).thenReturn(List.of(u1, u2));

            when(mapper.toModel(u1)).thenReturn(new User("u1", "Pa!12345"));
            when(mapper.toModel(u2)).thenReturn(new User("u2", "Pa!12345"));

            List<User> result = repository.findByNameName("John");

            assertEquals(2, result.size());
        }

        @Test
        void delete_ShouldConvertAndDeleteEntity() {
            User user = new User("mark", "Pa!12345");
            UserMongoDataModel dataModel = new UserMongoDataModel("mark", "Pa!12345", new Role("USER"));
            when(mapper.toEntity(user)).thenReturn(dataModel);

            repository.delete(user);

            verify(mongoRepo).delete(dataModel);
        }

        @Test
        void searchUsers_ShouldApplyPaginationAndFilter() {
            UserMongoDataModel u1 = new UserMongoDataModel("a", "Pa!12345", new Role("USER"));
            UserMongoDataModel u2 = new UserMongoDataModel("b", "Pa!12345", new Role("USER"));
            when(mongoRepo.findAll()).thenReturn(List.of(u1, u2));

            User m1 = new User("a", "Pa!12345");
            User m2 = new User("b", "Pa!12345");
            m1.setName("Anna");
            m2.setName("Bella");

            when(mapper.toModel(u1)).thenReturn(m1);
            when(mapper.toModel(u2)).thenReturn(m2);

            Page page = new Page(1, 1);
            SearchUsersQuery query = new SearchUsersQuery(null, "A");

            List<User> result = repository.searchUsers(page, query);

            assertEquals(1, result.size());
            assertEquals("a", result.get(0).getUsername());
        }

        @Test
        void saveAll_ShouldConvertAndReturnMappedEntities() {
            User u1 = new User("john", "Pa!12345");
            UserMongoDataModel d1 = new UserMongoDataModel("john", "Pa!12345", new Role("USER"));

            when(mapper.toEntity(u1)).thenReturn(d1);
            when(mongoRepo.saveAll(List.of(d1))).thenReturn(List.of(d1));
            when(mapper.toModel(d1)).thenReturn(u1);

            List<User> result = repository.saveAll(List.of(u1));

            assertEquals(1, result.size());
            assertEquals("john", result.get(0).getUsername());
        }
    }
}