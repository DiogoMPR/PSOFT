package pt.psoft.g1.psoftg1.shared.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Opaque-box tests for {@link UploadFileResponse}.
 * <p>
 * These tests validate the class behavior based only on its public API.
 * </p>
 */
class UploadFileResponseTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void constructor_ShouldAssignAllFieldsCorrectly() {
            // Arrange
            String expectedFileName = "document.pdf";
            String expectedDownloadUri = "https://example.com/files/document.pdf";
            String expectedFileType = "application/pdf";
            long expectedSize = 2048L;

            // Act
            UploadFileResponse response = new UploadFileResponse(
                    expectedFileName, expectedDownloadUri, expectedFileType, expectedSize
            );

            // Assert
            assertAll(
                    () -> assertEquals(expectedFileName, response.getFileName(),
                            "File name should match the one provided in the constructor."),
                    () -> assertEquals(expectedDownloadUri, response.getFileDownloadUri(),
                            "Download URI should match the one provided in the constructor."),
                    () -> assertEquals(expectedFileType, response.getFileType(),
                            "File type should match the one provided in the constructor."),
                    () -> assertEquals(expectedSize, response.getSize(),
                            "Size should match the one provided in the constructor.")
            );
        }

        @Test
        void getFileName_ShouldReturnCorrectValue() {
            // Arrange
            UploadFileResponse response = new UploadFileResponse("photo.png", "https://example.com/photo.png", "image/png", 1234L);

            // Act
            String result = response.getFileName();

            // Assert
            assertEquals("photo.png", result, "getFileName() should return the file name passed to the constructor.");
        }

        @Test
        void getFileDownloadUri_ShouldReturnCorrectValue() {
            // Arrange
            UploadFileResponse response = new UploadFileResponse("file.txt", "https://example.com/file.txt", "text/plain", 512L);

            // Act
            String result = response.getFileDownloadUri();

            // Assert
            assertEquals("https://example.com/file.txt", result,
                    "getFileDownloadUri() should return the download URL passed to the constructor.");
        }

        @Test
        void getFileType_ShouldReturnCorrectValue() {
            // Arrange
            UploadFileResponse response = new UploadFileResponse("file.txt", "https://example.com/file.txt", "text/plain", 512L);

            // Act
            String result = response.getFileType();

            // Assert
            assertEquals("text/plain", result,
                    "getFileType() should return the file type provided in the constructor.");
        }

        @Test
        void getSize_ShouldReturnCorrectValue() {
            // Arrange
            long expectedSize = 4096L;
            UploadFileResponse response = new UploadFileResponse("archive.zip", "https://example.com/archive.zip", "application/zip", expectedSize);

            // Act
            long result = response.getSize();

            // Assert
            assertEquals(expectedSize, result, "getSize() should return the correct file size.");
        }

        @Test
        void toString_ShouldReturnNonNullString() {
            // Arrange
            UploadFileResponse response = new UploadFileResponse("video.mp4", "https://example.com/video.mp4", "video/mp4", 9999L);

            // Act
            String result = response.toString();

            // Assert
            assertNotNull(result, "toString() should not return null.");
            assertTrue(result.startsWith("pt.psoft.g1.psoftg1.shared.api.UploadFileResponse@"),
                    "Default toString() should contain the class name and hash code.");
        }
    }
}