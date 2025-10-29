package pt.psoft.g1.psoftg1.bookmanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for {@link IsbnDTO}.
 * <p>
 * This test suite ensures the correct behavior of the IsbnDTO class,
 * including validation of getter/setter functionality and internal state integrity.
 * </p>
 */
class IsbnDTOTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that the getter and setter correctly store and retrieve the ISBN value.
         */
        @Test
        void shouldStoreAndRetrieveIsbnValueCorrectly() {
            // Arrange
            IsbnDTO dto = new IsbnDTO();
            String expectedIsbn = "978-972-40-9999-8";

            // Act
            dto.setIsbn(expectedIsbn);
            String actualIsbn = dto.getIsbn();

            // Assert
            assertEquals(expectedIsbn, actualIsbn, "The ISBN value retrieved should match the one set.");
        }

        /**
         * Ensures that the ISBN can be updated with a new value.
         */
        @Test
        void shouldAllowUpdatingIsbnValue() {
            // Arrange
            IsbnDTO dto = new IsbnDTO();
            dto.setIsbn("111-1111111111");

            // Act
            dto.setIsbn("222-2222222222");

            // Assert
            assertEquals("222-2222222222", dto.getIsbn(), "ISBN should reflect the last value assigned.");
        }

        /**
         * Ensures that a newly created DTO has a null ISBN by default.
         */
        @Test
        void shouldHaveNullIsbnByDefault() {
            // Arrange & Act
            IsbnDTO dto = new IsbnDTO();

            // Assert
            assertNull(dto.getIsbn(), "A new IsbnDTO instance should have a null ISBN by default.");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {
        /**
         * Ensures that internal state is directly affected by the setter.
         * In this simple DTO, this confirms field assignment works as expected.
         */
        @Test
        void internalStateShouldReflectSetterAssignment() throws Exception {
            // Arrange
            IsbnDTO dto = new IsbnDTO();
            String isbnValue = "978-989-26-8888-4";

            // Act
            dto.setIsbn(isbnValue);
            var field = IsbnDTO.class.getDeclaredField("isbn");
            field.setAccessible(true);
            Object internalValue = field.get(dto);

            // Assert
            assertEquals(isbnValue, internalValue, "The private field 'isbn' should match the value set via setter.");
        }

        /**
         * Ensures that modifying the private field directly affects the getter output.
         */
        @Test
        void getterShouldReflectDirectFieldModification() throws Exception {
            // Arrange
            IsbnDTO dto = new IsbnDTO();
            var field = IsbnDTO.class.getDeclaredField("isbn");
            field.setAccessible(true);
            String manipulatedValue = "000-0000000000";

            // Act
            field.set(dto, manipulatedValue);

            // Assert
            assertEquals(manipulatedValue, dto.getIsbn(),
                    "Getter should reflect changes made directly to the private field 'isbn'.");
        }
    }
}