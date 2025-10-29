package pt.psoft.g1.psoftg1.shared.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;
import pt.psoft.g1.psoftg1.shared.services.FileStorageService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link FileUtils}.
 */
class FileUtilsTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void doUploadFile_ShouldThrowException_WhenAnyArgumentIsNull() {
            // Arrange
            FileStorageService mockStorage = mock(FileStorageService.class);
            MultipartFile mockFile = mock(MultipartFile.class);

            // Act & Assert
            Exception e1 = assertThrows(Exception.class, () -> FileUtils.doUploadFile(null, "id", mockFile));
            assertTrue(e1.getMessage().contains("fileStorageService"), "Should fail when storage service is null");

            Exception e2 = assertThrows(Exception.class, () -> FileUtils.doUploadFile(mockStorage, null, mockFile));
            assertTrue(e2.getMessage().contains("id"), "Should fail when ID is null");

            Exception e3 = assertThrows(Exception.class, () -> FileUtils.doUploadFile(mockStorage, "id", null));
            assertTrue(e3.getMessage().contains("file"), "Should fail when file is null");

            verify(mockStorage, never()).storeFile(any(), any());
        }
    }
}