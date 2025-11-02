package pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.relational_redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pt.psoft.g1.psoftg1.shared.model.Name;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Redis.UserRedisDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.UserSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserRedisMapper;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl.UserSQLMapper;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.services.SearchUsersQuery;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.repositories.impl.relational.SpringDataUserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserRepositoryRedisImplTest {

    @Mock
    private SpringDataUserRepository sqlRepo;

    @Mock
    private RedisUserSpringRepo redisRepo;

    @Mock
    private UserSQLMapper sqlMapper;

    @Mock
    private UserRedisMapper redisMapper;

    @InjectMocks
    private UserRepositoryRedisImpl repository;

    private User user;
    private UserSQLDataModel sqlModel;
    private UserRedisDataModel redisModel;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        user = mock(User.class);
        sqlModel = mock(UserSQLDataModel.class);
        redisModel = mock(UserRedisDataModel.class);

        when(user.getId()).thenReturn("user1");
        when(user.getUsername()).thenReturn("johndoe");
        when(user.getName()).thenReturn(new Name("John Doe"));
        when(sqlModel.getUsername()).thenReturn("johndoe");
    }

    // --- TESTE SAVE ---

    @Test
    void save_shouldPersistInSQLAndCache() {
        when(sqlMapper.toDataModel(user)).thenReturn(sqlModel);
        when(sqlRepo.save(sqlModel)).thenReturn(sqlModel);
        when(sqlMapper.toDomain(sqlModel)).thenReturn(user);
        when(redisMapper.toDataModel(user)).thenReturn(redisModel);
        when(redisModel.getId()).thenReturn("user1");

        User result = repository.save(user);

        assertNotNull(result);
        assertEquals(user, result);
        verify(sqlRepo, times(1)).save(sqlModel);
        verify(redisRepo, times(1)).save(redisModel);
    }

    // --- TESTE SAVEALL ---

    @Test
    void saveAll_shouldSaveEachUserAndWriteToCache() {
        when(sqlMapper.toDataModel(user)).thenReturn(sqlModel);
        when(sqlRepo.saveAll(any())).thenReturn(List.of(sqlModel));
        when(sqlMapper.toDomain(sqlModel)).thenReturn(user);
        when(redisMapper.toDataModel(user)).thenReturn(redisModel);
        when(redisModel.getId()).thenReturn("user1");

        List<User> saved = repository.saveAll(List.of(user));

        assertEquals(1, saved.size());
        assertEquals(user, saved.get(0));
        verify(sqlRepo).saveAll(any());
        verify(redisRepo).save(redisModel);
    }

    // --- TESTE FIND BY ID (CACHE HIT) ---

    @Test
    void findById_shouldReturnFromCache_whenPresent() {
        when(redisRepo.findById("user1")).thenReturn(Optional.of(redisModel));
        when(redisMapper.toDomain(redisModel)).thenReturn(user);

        Optional<User> result = repository.findById("user1");

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
        verify(redisRepo).findById("user1");
        verifyNoInteractions(sqlRepo);
    }

    // --- TESTE FIND BY ID (CACHE MISS) ---

    @Test
    void findById_shouldReturnFromSQLAndCacheIt_whenCacheMiss() {
        when(redisRepo.findById("user1")).thenReturn(Optional.empty());
        when(sqlRepo.findById("user1")).thenReturn(Optional.of(sqlModel));
        when(sqlMapper.toDomain(sqlModel)).thenReturn(user);
        when(redisMapper.toDataModel(user)).thenReturn(redisModel);
        when(redisModel.getId()).thenReturn("user1");

        Optional<User> result = repository.findById("user1");

        assertTrue(result.isPresent());
        verify(sqlRepo).findById("user1");
        verify(redisRepo).save(redisModel);
    }

    // --- TESTE FIND BY USERNAME ---

    @Test
    void findByUsername_shouldReturnFromSQLAndCacheIt() {
        when(sqlRepo.findByUsername("johndoe")).thenReturn(Optional.of(sqlModel));
        when(sqlMapper.toDomain(sqlModel)).thenReturn(user);
        when(redisMapper.toDataModel(user)).thenReturn(redisModel);
        when(redisModel.getId()).thenReturn("user1");

        Optional<User> result = repository.findByUsername("johndoe");

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
        verify(sqlRepo).findByUsername("johndoe");
        verify(redisRepo).save(redisModel);
    }

    // --- TESTE SEARCH USERS ---

    @Test
    void searchUsers_shouldFilterByUsernameAndFullName() {
        Page page = new Page(1, 10);
        SearchUsersQuery query = new SearchUsersQuery("johndoe", "John Doe");

        UserSQLDataModel model1 = mock(UserSQLDataModel.class);
        when(model1.getName()).thenReturn(new pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameSQLDataModel("John Doe"));
        when(sqlMapper.toDomain(model1)).thenReturn(user);
        when(user.getUsername()).thenReturn("johndoe");
        when(user.getName()).thenReturn(new Name("John Doe"));
        when(sqlRepo.findAll()).thenReturn(List.of(model1));

        List<User> result = repository.searchUsers(page, query);

        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
    }

    // --- TESTE FIND BY NAME NAME ---

    @Test
    void findByNameName_shouldReturnMatchingUsers() {
        when(sqlRepo.findByNameName("John")).thenReturn(List.of(sqlModel));
        when(sqlMapper.toDomain(sqlModel)).thenReturn(user);

        List<User> result = repository.findByNameName("John");

        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
        verify(sqlRepo).findByNameName("John");
    }

    // --- TESTE FIND BY NAME CONTAINS ---

    @Test
    void findByNameNameContains_shouldReturnUsersContainingSubstring() {
        when(sqlRepo.findAll()).thenReturn(List.of(sqlModel));
        pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameSQLDataModel name =
                new pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameSQLDataModel("Johnny");
        when(sqlModel.getName()).thenReturn(name);
        when(sqlMapper.toDomain(sqlModel)).thenReturn(user);

        List<User> result = repository.findByNameNameContains("John");

        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
    }

    // --- TESTE DELETE ---

    @Test
    void delete_shouldRemoveFromSQLAndCache() {
        when(sqlMapper.toDataModel(user)).thenReturn(sqlModel);
        when(user.getId()).thenReturn("user1");

        repository.delete(user);

        verify(sqlRepo).delete(sqlModel);
        verify(redisRepo).deleteById("user1");
    }
}
