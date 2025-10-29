package pt.psoft.g1.psoftg1.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class NameTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void constructor_ShouldTrimAndStoreValidName() {
            Name name = new Name("   Alice   ");
            assertEquals("Alice", name.toString(), "Name should be trimmed and stored correctly");
        }

        @Test
        void constructor_ShouldThrowException_WhenNameIsNull() {
            Exception ex = assertThrows(IllegalArgumentException.class, () -> new Name(null));
            assertEquals("Name cannot be null", ex.getMessage());
        }

        @Test
        void constructor_ShouldThrowException_WhenNameIsEmpty() {
            Exception ex = assertThrows(IllegalArgumentException.class, () -> new Name("   "));
            assertEquals("Name cannot be empty", ex.getMessage());
        }

        @Test
        void constructor_ShouldThrowException_WhenNameIsTooLong() {
            String longName = "A".repeat(151);
            Exception ex = assertThrows(IllegalArgumentException.class, () -> new Name(longName));
            assertEquals("Name is too long", ex.getMessage());
        }

        @Test
        void toString_ShouldReturnExactName() {
            Name name = new Name("Bob");
            assertEquals("Bob", name.toString());
        }

        @Test
        void setName_ShouldTrimAndAcceptPrintableCharacters() {
            Name name = new Name("John");
            name.setName("   Jane   ");
            assertEquals("Jane", name.toString());
        }

        @Test
        void setName_ShouldThrow_WhenNameIsNull() {
            Name name = new Name("Valid");
            Exception ex = assertThrows(IllegalArgumentException.class, () -> name.setName(null));
            assertEquals("Name cannot be null", ex.getMessage());
        }

        @Test
        void setName_ShouldThrow_WhenNameIsEmpty() {
            Name name = new Name("Valid");
            Exception ex = assertThrows(IllegalArgumentException.class, () -> name.setName("  "));
            assertEquals("Name cannot be empty", ex.getMessage());
        }

        @Test
        void setName_ShouldThrow_WhenNameTooLong() {
            Name name = new Name("Valid");
            String tooLong = "Z".repeat(200);
            Exception ex = assertThrows(IllegalArgumentException.class, () -> name.setName(tooLong));
            assertEquals("Name is too long", ex.getMessage());
        }

        @Test
        void protectedConstructor_ShouldBeAccessibleViaReflection() throws Exception {
            Constructor<Name> ctor = Name.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            Name instance = ctor.newInstance();
            assertNotNull(instance, "Protected constructor should be invokable via reflection");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        @Test
        void protectedConstructor_ShouldExistAndBeProtected() throws NoSuchMethodException {
            Constructor<Name> ctor = Name.class.getDeclaredConstructor();
            assertTrue(Modifier.isProtected(ctor.getModifiers()), "Default constructor should be protected");
        }

        @Test
        void setName_MethodShouldExistAndBePublic() throws NoSuchMethodException {
            assertDoesNotThrow(() -> {
                Name.class.getDeclaredMethod("setName", String.class);
            }, "setName(String) method should exist");
            assertTrue(Modifier.isPublic(Name.class.getDeclaredMethod("setName", String.class).getModifiers()),
                    "setName(String) should be public");
        }
    }
}
