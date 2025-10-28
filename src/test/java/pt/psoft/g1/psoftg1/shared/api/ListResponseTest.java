package pt.psoft.g1.psoftg1.shared.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Opaque-box tests for {@link ListResponse}.
 * <p>
 * These tests validate the public behavior of the ListResponse class,
 * without relying on its internal implementation details.
 * </p>
 */
class ListResponseTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_ShouldStoreItemsCorrectly() {
            // Arrange
            List<String> expectedItems = List.of("A", "B", "C");

            // Act
            ListResponse<String> response = new ListResponse<>(expectedItems);

            // Assert
            assertEquals(expectedItems, response.getItems(),
                    "The ListResponse should store and return the same list of items.");
        }

        @Test
        void getItems_ShouldReturnEmptyList_WhenConstructedWithEmptyList() {
            // Arrange
            List<String> emptyList = List.of();

            // Act
            ListResponse<String> response = new ListResponse<>(emptyList);

            // Assert
            assertTrue(response.getItems().isEmpty(),
                    "When constructed with an empty list, getItems() should return an empty list.");
        }

        @Test
        void setItems_ShouldUpdateTheListSuccessfully() {
            // Arrange
            List<String> initialItems = List.of("Item1");
            ListResponse<String> response = new ListResponse<>(initialItems);
            List<String> newItems = List.of("New1", "New2");

            // Act
            response.setItems(newItems);

            // Assert
            assertEquals(newItems, response.getItems(),
                    "setItems() should replace the existing list with the new one.");
        }

        @Test
        void equals_ShouldReturnTrue_ForIdenticalObjects() {
            // Arrange
            List<String> list = List.of("Same");
            ListResponse<String> response1 = new ListResponse<>(list);
            ListResponse<String> response2 = new ListResponse<>(list);

            // Act
            boolean result = response1.equals(response2);

            // Assert
            assertTrue(result, "Two ListResponse instances with identical contents should be equal.");
        }

        @Test
        void equals_ShouldReturnFalse_ForDifferentObjects() {
            // Arrange
            ListResponse<String> response1 = new ListResponse<>(List.of("A"));
            ListResponse<String> response2 = new ListResponse<>(List.of("B"));

            // Act
            boolean result = response1.equals(response2);

            // Assert
            assertFalse(result, "Two ListResponse instances with different lists should not be equal.");
        }

        @Test
        void hashCode_ShouldBeEqual_ForObjectsWithSameData() {
            // Arrange
            List<String> list = List.of("X", "Y");
            ListResponse<String> response1 = new ListResponse<>(list);
            ListResponse<String> response2 = new ListResponse<>(list);

            // Act
            int hash1 = response1.hashCode();
            int hash2 = response2.hashCode();

            // Assert
            assertEquals(hash1, hash2,
                    "Objects with the same content should have equal hash codes.");
        }

        @Test
        void toString_ShouldContainItemValues() {
            // Arrange
            List<String> list = List.of("Alpha", "Beta");
            ListResponse<String> response = new ListResponse<>(list);

            // Act
            String result = response.toString();

            // Assert
            assertTrue(result.contains("Alpha") && result.contains("Beta"),
                    "The toString() output should contain the list items' string values.");
        }
    }
}