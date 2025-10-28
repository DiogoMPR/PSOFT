package pt.psoft.g1.psoftg1.shared.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileStoragePropertiesTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldSetAndGetUploadDirProperly() {
            FileStorageProperties props = new FileStorageProperties();
            props.setUploadDir("uploads");
            assertEquals("uploads", props.getUploadDir(),
                    "Upload directory should match the value set");
        }

        @Test
        void shouldSetAndGetPhotoMaxSizeProperly() {
            FileStorageProperties props = new FileStorageProperties();
            props.setPhotoMaxSize(2048L);
            assertEquals(2048L, props.getPhotoMaxSize(),
                    "Photo max size should match the value set");
        }

        @Test
        void defaultValues_ShouldBeNullOrZero() {
            FileStorageProperties props = new FileStorageProperties();
            assertNull(props.getUploadDir(), "Upload directory should be null by default");
            assertEquals(0, props.getPhotoMaxSize(), "Photo max size should default to 0");
        }

        @Test
        void shouldAllowMultipleAssignments() {
            FileStorageProperties props = new FileStorageProperties();
            props.setUploadDir("dir1");
            props.setUploadDir("dir2");
            assertEquals("dir2", props.getUploadDir(), "Latest value should overwrite previous one");

            props.setPhotoMaxSize(100);
            props.setPhotoMaxSize(500);
            assertEquals(500, props.getPhotoMaxSize(), "Latest value should overwrite previous one");
        }
    }
}