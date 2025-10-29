package pt.psoft.g1.psoftg1.shared.services;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.web.multipart.MultipartFile;
import pt.psoft.g1.psoftg1.exceptions.FileStorageException;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.shared.api.UploadFileResponse;
import pt.psoft.g1.psoftg1.shared.model.FileUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FileStorageServiceTest {

    FileStorageService service;
    Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        tempDir = Files.createTempDirectory("uploads-test");
        FileStorageProperties props = new FileStorageProperties();
        props.setUploadDir(tempDir.toString());
        props.setPhotoMaxSize(10_000_000L);
        service = new FileStorageService(props);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.walk(tempDir)
                .map(Path::toFile)
                .forEach(f -> { if (f.exists()) f.delete(); });
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void storeFile_ShouldSaveFileToDisk() throws IOException {
            MultipartFile file = mock(MultipartFile.class);
            when(file.getOriginalFilename()).thenReturn("photo.jpg");
            InputStream is = new ByteArrayInputStream("fakeimg".getBytes());
            when(file.getInputStream()).thenReturn(is);

            String prefix = "12345";
            String fileName = service.storeFile(prefix, file);

            assertTrue(Files.exists(tempDir.resolve(fileName)));
        }

        @Test
        void storeFile_ShouldThrowException_WhenWriteFails() throws IOException {
            MultipartFile file = mock(MultipartFile.class);
            when(file.getOriginalFilename()).thenReturn("fail.jpg");
            when(file.getInputStream()).thenThrow(new IOException("Cannot read"));

            assertThrows(FileStorageException.class, () -> service.storeFile("abc", file));
        }

        @Test
        void deleteFile_ShouldRemoveExistingFile() throws IOException {
            Path filePath = tempDir.resolve("sample.png");
            Files.createFile(filePath);

            assertTrue(Files.exists(filePath));
            service.deleteFile("sample.png");
            assertFalse(Files.exists(filePath));
        }

        @Test
        void deleteFile_ShouldThrowException_WhenFileDoesNotExist() {
            assertThrows(NotFoundException.class, () -> service.deleteFile("missing.png"));
        }

        @Test
        void deleteFile_ShouldThrowException_WhenFileIsNull() {
            assertThrows(IllegalArgumentException.class, () -> service.deleteFile(null));
        }

        @Test
        void getFile_ShouldReturnBytes_WhenFileExists() throws IOException {
            Path filePath = tempDir.resolve("file.txt");
            Files.writeString(filePath, "hello");

            byte[] bytes = service.getFile("file.txt");
            assertNotNull(bytes);
            assertEquals("hello", new String(bytes));
        }

        @Test
        void getFile_ShouldReturnNull_WhenFileDoesNotExist() {
            assertNull(service.getFile("nonexistent.jpg"));
        }

        @Test
        void getRequestPhoto_ShouldReturnUuidWithExtension_WhenValidImage() throws Exception {
            MultipartFile file = mock(MultipartFile.class);
            when(file.getSize()).thenReturn(1000L);
            when(file.getContentType()).thenReturn("image/png");
            when(file.getOriginalFilename()).thenReturn("myimage.png");

            MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class);
            fileUtilsMock.when(() -> FileUtils.doUploadFile(any(), anyString(), any()))
                    .thenReturn(new UploadFileResponse("ok", "ok", "ok", 1));

            String result = service.getRequestPhoto(file);

            assertNotNull(result);
            assertTrue(result.endsWith(".png"));
            fileUtilsMock.close();
        }

        @Test
        void getRequestPhoto_ShouldThrow_WhenFileTooLarge() {
            MultipartFile file = mock(MultipartFile.class);
            when(file.getSize()).thenReturn(20_000_000L);

            assertThrows(ValidationException.class, () -> service.getRequestPhoto(file));
        }

        @Test
        void getRequestPhoto_ShouldThrow_WhenContentTypeIsNull() {
            MultipartFile file = mock(MultipartFile.class);
            when(file.getSize()).thenReturn(1000L);
            when(file.getContentType()).thenReturn(null);

            assertThrows(ValidationException.class, () -> service.getRequestPhoto(file));
        }

        @Test
        void getRequestPhoto_ShouldThrow_WhenInvalidFormat() {
            MultipartFile file = mock(MultipartFile.class);
            when(file.getSize()).thenReturn(1000L);
            when(file.getContentType()).thenReturn("image/gif");

            assertThrows(ValidationException.class, () -> service.getRequestPhoto(file));
        }

        @Test
        void getRequestPhoto_ShouldReturnNull_WhenUploadFails() {
            MultipartFile file = mock(MultipartFile.class);
            when(file.getSize()).thenReturn(1000L);
            when(file.getContentType()).thenReturn("image/png");
            when(file.getOriginalFilename()).thenReturn("image.png");

            MockedStatic<FileUtils> fileUtilsMock = mockStatic(FileUtils.class);
            fileUtilsMock.when(() -> FileUtils.doUploadFile(any(), anyString(), any()))
                    .thenThrow(new RuntimeException("upload fail"));

            String result = service.getRequestPhoto(file);
            assertNull(result);
            fileUtilsMock.close();
        }

        @Test
        void getRequestPhoto_ShouldReturnNull_WhenFileIsNull() {
            assertNull(service.getRequestPhoto(null));
        }

        @Test
        void getExtension_ShouldReturnExtension_WhenFileHasDot() {
            Optional<String> ext = service.getExtension("image.jpeg");
            assertTrue(ext.isPresent());
            assertEquals("jpeg", ext.get());
        }

        @Test
        void getExtension_ShouldReturnEmpty_WhenFileIsNull() {
            Optional<String> ext = service.getExtension(null);
            assertTrue(ext.isEmpty());
        }

        @Test
        void getExtension_ShouldReturnEmpty_WhenNoDot() {
            Optional<String> ext = service.getExtension("file");
            assertTrue(ext.isEmpty());
        }
    }
}