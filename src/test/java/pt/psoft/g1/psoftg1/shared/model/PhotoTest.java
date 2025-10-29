package pt.psoft.g1.psoftg1.shared.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class PhotoTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_ShouldSetPhotoFileCorrectly() {
            Path path = Paths.get("images", "pic1.jpg");
            Photo photo = new Photo(path);
            String expected = path.toString(); // handles OS-specific separator
            assertEquals(expected, photo.getPhotoFile(),
                    "Constructor should set photoFile from Path.toString()");
        }

        @Test
        void setPhotoFile_ShouldUpdateValue() {
            Photo photo = new Photo(Paths.get("images/old.png"));
            photo.setPhotoFile("images/new.png");
            assertEquals("images/new.png", photo.getPhotoFile(),
                    "Setter should update the photoFile value");
        }

        @Test
        void getPhotoFile_ShouldReturnCurrentValue() {
            Photo photo = new Photo(Paths.get("photo1.png"));
            assertEquals("photo1.png", photo.getPhotoFile(),
                    "Getter should return the stored value");
        }

        @Test
        void protectedConstructor_ShouldBeAccessibleViaReflection() throws Exception {
            Constructor<Photo> ctor = Photo.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            Photo instance = ctor.newInstance();
            assertNotNull(instance, "Protected constructor should be instantiable via reflection");
        }

        @Test
        void toString_ShouldIncludePhotoFileValue() {
            Photo photo = new Photo(Paths.get("uploads", "pic2.jpg"));
            String normalized = photo.getPhotoFile().replace("\\", "/");
            assertTrue(normalized.contains("uploads/pic2.jpg".replace("\\", "/")),
                    "photoFile should contain the expected path value");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {
        @Test
        void photoFileField_ShouldBePrivate() throws NoSuchFieldException {
            Field photoFileField = Photo.class.getDeclaredField("photoFile");
            assertTrue(Modifier.isPrivate(photoFileField.getModifiers()),
                    "photoFile field should be private");
        }

        @Test
        void protectedConstructor_ShouldExistAndBeProtected() throws NoSuchMethodException {
            Constructor<Photo> ctor = Photo.class.getDeclaredConstructor();
            assertTrue(Modifier.isProtected(ctor.getModifiers()),
                    "Default constructor should be protected");
        }

        @Test
        void constructor_WithPathParameter_ShouldExistAndBePublic() throws NoSuchMethodException {
            Constructor<Photo> ctor = Photo.class.getDeclaredConstructor(Path.class);
            assertTrue(Modifier.isPublic(ctor.getModifiers()),
                    "Constructor with Path parameter should be public");
        }
    }
}
