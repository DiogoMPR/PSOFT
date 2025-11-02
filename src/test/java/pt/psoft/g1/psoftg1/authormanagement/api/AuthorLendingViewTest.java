package pt.psoft.g1.psoftg1.authormanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthorLendingViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldStoreAndRetrieveAuthorNameCorrectly() {
            // Arrange
            AuthorLendingView view = new AuthorLendingView();
            String expectedName = "Robert C. Martin";

            // Act
            view.setAuthorName(expectedName);
            String actualName = view.getAuthorName();

            // Assert
            assertEquals(expectedName, actualName);
        }

        @Test
        void shouldStoreAndRetrieveLendingCountCorrectly() {
            // Arrange
            AuthorLendingView view = new AuthorLendingView();
            Long expectedCount = 15L;

            // Act
            view.setLendingCount(expectedCount);
            Long actualCount = view.getLendingCount();

            // Assert
            assertEquals(expectedCount, actualCount);
        }

        @Test
        void shouldAllowNullValuesForFieldsIfNotValidated() {
            // Arrange
            AuthorLendingView view = new AuthorLendingView();

            // Act
            view.setAuthorName(null);
            view.setLendingCount(null);

            // Assert
            assertNull(view.getAuthorName());
            assertNull(view.getLendingCount());
        }

        @Test
        void shouldUseAllArgsConstructorCorrectly() {
            // Arrange
            String expectedName = "Martin Fowler";
            Long expectedCount = 8L;

            // Act
            AuthorLendingView view = new AuthorLendingView(expectedName, expectedCount);

            // Assert
            assertEquals(expectedName, view.getAuthorName());
            assertEquals(expectedCount, view.getLendingCount());
        }

        @Test
        void shouldUseNoArgsConstructorCorrectly() {
            // Arrange & Act
            AuthorLendingView view = new AuthorLendingView();

            // Assert
            assertNull(view.getAuthorName());
            assertNull(view.getLendingCount());
        }

        @Test
        void shouldSupportFieldUpdatesAfterConstruction() {
            // Arrange
            AuthorLendingView view = new AuthorLendingView("Initial Author", 3L);

            // Act
            view.setAuthorName("Updated Author");
            view.setLendingCount(5L);

            // Assert
            assertEquals("Updated Author", view.getAuthorName());
            assertEquals(5L, view.getLendingCount());
        }

        @Test
        void shouldBeEqualWhenAllFieldsAreEqual() {
            // Arrange
            AuthorLendingView view1 = new AuthorLendingView("Author", 10L);
            AuthorLendingView view2 = new AuthorLendingView("Author", 10L);

            // Act & Assert
            assertEquals(view1, view2);
            assertEquals(view1.hashCode(), view2.hashCode());
        }

        @Test
        void shouldNotBeEqualWhenFieldsDiffer() {
            // Arrange
            AuthorLendingView view1 = new AuthorLendingView("Author A", 10L);
            AuthorLendingView view2 = new AuthorLendingView("Author B", 20L);

            // Act & Assert
            assertNotEquals(view1, view2);
        }

        @Test
        void shouldGenerateMeaningfulToString() {
            // Arrange
            AuthorLendingView view = new AuthorLendingView("Kent Beck", 25L);

            // Act
            String toStringResult = view.toString();

            // Assert
            assertTrue(toStringResult.contains("authorName"));
            assertTrue(toStringResult.contains("lendingCount"));
            assertTrue(toStringResult.contains("Kent Beck"));
        }

        @Test
        void shouldHandleZeroAndNegativeLendingCounts() {
            // Arrange
            AuthorLendingView zeroLendings = new AuthorLendingView("Author Zero", 0L);
            AuthorLendingView negativeLendings = new AuthorLendingView("Author Negative", -5L);

            // Act & Assert
            assertEquals(0L, zeroLendings.getLendingCount());
            assertEquals(-5L, negativeLendings.getLendingCount());
        }

        @Test
        void shouldAllowLongAuthorNames() {
            // Arrange
            String longName = "A".repeat(300);
            AuthorLendingView view = new AuthorLendingView();

            // Act
            view.setAuthorName(longName);

            // Assert
            assertEquals(longName, view.getAuthorName());
        }

        @Test
        void shouldAllowLargeLendingCounts() {
            // Arrange
            long largeValue = Long.MAX_VALUE;
            AuthorLendingView view = new AuthorLendingView();

            // Act
            view.setLendingCount(largeValue);

            // Assert
            assertEquals(largeValue, view.getLendingCount());
        }
    }
}