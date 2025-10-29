package pt.psoft.g1.psoftg1.shared.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.ClassPathResource;
import pt.psoft.g1.psoftg1.shared.model.ForbiddenName;
import pt.psoft.g1.psoftg1.shared.repositories.ForbiddenNameRepository;

import java.io.ByteArrayInputStream;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ForbiddenNameServiceImplTest {

    @Mock
    private ForbiddenNameRepository repo;

    @InjectMocks
    private ForbiddenNameServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void loadDataFromFile_ShouldSaveNewNames_WhenNotInRepository() throws Exception {
            String fileName = "test-forbidden.txt";
            String fileContent = "Admin\nRoot\nTestUser\n";

            ClassPathResource mockResource = mock(ClassPathResource.class);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent.getBytes());
            when(mockResource.getInputStream()).thenReturn(inputStream);

            ForbiddenNameServiceImpl spyService = spy(service);
            doReturn(mockResource).when(spyService).getClassPathResource(fileName);

            when(repo.findByForbiddenName(anyString())).thenReturn(Optional.empty());

            spyService.loadDataFromFile(fileName);

            verify(repo, times(3)).save(any(ForbiddenName.class));
        }

        @Test
        void loadDataFromFile_ShouldNotSaveDuplicates_WhenNameAlreadyExists() throws Exception {
            String fileName = "test-forbidden.txt";
            String fileContent = "Admin\nAdmin\nUser\n";

            ClassPathResource mockResource = mock(ClassPathResource.class);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent.getBytes());
            when(mockResource.getInputStream()).thenReturn(inputStream);

            ForbiddenNameServiceImpl spyService = spy(service);
            doReturn(mockResource).when(spyService).getClassPathResource(fileName);

            when(repo.findByForbiddenName("Admin")).thenReturn(Optional.of(new ForbiddenName("Admin")));
            when(repo.findByForbiddenName("User")).thenReturn(Optional.empty());

            spyService.loadDataFromFile(fileName);

            verify(repo, times(1)).save(any(ForbiddenName.class));
        }

        @Test
        void loadDataFromFile_ShouldTrimAndSaveNamesProperly() throws Exception {
            String fileName = "trimmed.txt";
            String fileContent = " Admin  \n Root \n";

            ClassPathResource mockResource = mock(ClassPathResource.class);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent.getBytes());
            when(mockResource.getInputStream()).thenReturn(inputStream);

            ForbiddenNameServiceImpl spyService = spy(service);
            doReturn(mockResource).when(spyService).getClassPathResource(fileName);

            when(repo.findByForbiddenName(anyString())).thenReturn(Optional.empty());

            spyService.loadDataFromFile(fileName);

            ArgumentCaptor<ForbiddenName> captor = ArgumentCaptor.forClass(ForbiddenName.class);
            verify(repo, times(2)).save(captor.capture());
        }
    }
}