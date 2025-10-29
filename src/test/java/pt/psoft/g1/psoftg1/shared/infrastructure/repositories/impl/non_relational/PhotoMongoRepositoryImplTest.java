package pt.psoft.g1.psoftg1.shared.infrastructure.repositories.impl.non_relational;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pt.psoft.g1.psoftg1.shared.repositories.PhotoRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PhotoMongoRepositoryImplTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void deleteByPhotoFile_ShouldDelegateCallToSpringDataRepository() {
            // Arrange
            SpringDataMongoPhotoRepository mockSpringRepo = Mockito.mock(SpringDataMongoPhotoRepository.class);
            PhotoRepository photoRepo = new PhotoMongoRepositoryImpl(mockSpringRepo);
            String testPhotoFile = "uploads/image.png";

            // Act
            photoRepo.deleteByPhotoFile(testPhotoFile);

            // Assert
            verify(mockSpringRepo, times(1)).deleteByPhotoFile(testPhotoFile);
            verifyNoMoreInteractions(mockSpringRepo);
        }

        @Test
        void deleteByPhotoFile_WithNull_ShouldStillDelegateCall() {
            // Arrange
            SpringDataMongoPhotoRepository mockSpringRepo = Mockito.mock(SpringDataMongoPhotoRepository.class);
            PhotoMongoRepositoryImpl repo = new PhotoMongoRepositoryImpl(mockSpringRepo);

            // Act
            repo.deleteByPhotoFile(null);

            // Assert
            verify(mockSpringRepo, times(1)).deleteByPhotoFile(null);
        }

        @Test
        void deleteByPhotoFile_WithEmptyString_ShouldDelegateCall() {
            // Arrange
            SpringDataMongoPhotoRepository mockSpringRepo = Mockito.mock(SpringDataMongoPhotoRepository.class);
            PhotoMongoRepositoryImpl repo = new PhotoMongoRepositoryImpl(mockSpringRepo);

            // Act
            repo.deleteByPhotoFile("");

            // Assert
            verify(mockSpringRepo, times(1)).deleteByPhotoFile("");
        }

        @Test
        void repository_ShouldImplementPhotoRepositoryInterface() {
            // Arrange
            SpringDataMongoPhotoRepository mockSpringRepo = Mockito.mock(SpringDataMongoPhotoRepository.class);
            PhotoMongoRepositoryImpl repo = new PhotoMongoRepositoryImpl(mockSpringRepo);

            // Act & Assert
            assertTrue(repo instanceof PhotoRepository,
                    "PhotoMongoRepositoryImpl should implement PhotoRepository interface.");
        }
    }
}