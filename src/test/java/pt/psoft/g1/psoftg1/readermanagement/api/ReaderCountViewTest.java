package pt.psoft.g1.psoftg1.readermanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ReaderCountView}.
 * <p>
 * These are opaque-box tests (black-box), focusing on verifying the public
 * behavior of {@code ReaderCountView} without inspecting its internal implementation.
 * The tests ensure that the class correctly handles property assignment,
 * equality, and string representation.
 * </p>
 */
class ReaderCountViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that getter and setter for readerView work as expected.
         */
        @Test
        void shouldSetAndGetReaderViewCorrectly() {
            ReaderCountView view = new ReaderCountView();
            ReaderView mockReader = new ReaderView();
            view.setReaderView(mockReader);

            assertEquals(mockReader, view.getReaderView(),
                    "Expected getter to return the same ReaderView instance that was set");
        }

        /**
         * Ensures that getter and setter for lendingCount work as expected.
         */
        @Test
        void shouldSetAndGetLendingCountCorrectly() {
            ReaderCountView view = new ReaderCountView();
            view.setLendingCount(10L);

            assertEquals(10L, view.getLendingCount(),
                    "Expected lendingCount to be correctly retrieved after being set");
        }

        /**
         * Ensures that two ReaderCountView objects with the same values are equal.
         */
        @Test
        void shouldBeEqualWhenFieldsAreSame() {
            ReaderView reader = new ReaderView();
            ReaderCountView view1 = new ReaderCountView();
            view1.setReaderView(reader);
            view1.setLendingCount(5L);

            ReaderCountView view2 = new ReaderCountView();
            view2.setReaderView(reader);
            view2.setLendingCount(5L);

            assertEquals(view1, view2, "Expected objects with same field values to be equal");
            assertEquals(view1.hashCode(), view2.hashCode(),
                    "Expected equal objects to have same hash code");
        }

        /**
         * Ensures that two ReaderCountView objects with different values are not equal.
         */
        @Test
        void shouldNotBeEqualWhenFieldsDiffer() {
            ReaderView reader1 = new ReaderView();
            ReaderView reader2 = new ReaderView();

            ReaderCountView view1 = new ReaderCountView();
            view1.setReaderView(reader1);
            view1.setLendingCount(3L);

            ReaderCountView view2 = new ReaderCountView();
            view2.setReaderView(reader2);
            view2.setLendingCount(8L);

            assertNotEquals(view1, view2, "Expected objects with different fields to be unequal");
        }

        /**
         * Ensures toString() contains expected field names.
         */
        @Test
        void shouldContainFieldNamesInToString() {
            ReaderView reader = new ReaderView();
            ReaderCountView view = new ReaderCountView();
            view.setReaderView(reader);
            view.setLendingCount(2L);

            String str = view.toString();
            assertTrue(str.contains("readerView"), "Expected toString() to include 'readerView'");
            assertTrue(str.contains("lendingCount"), "Expected toString() to include 'lendingCount'");
        }

        /**
         * Ensures that a ReaderCountView with null fields can still be created and compared safely.
         */
        @Test
        void shouldHandleNullFieldsGracefully() {
            ReaderCountView view1 = new ReaderCountView();
            ReaderCountView view2 = new ReaderCountView();

            assertEquals(view1, view2, "Expected two instances with null fields to be equal");
            assertDoesNotThrow(() -> view1.toString(), "Expected toString() to handle nulls safely");
        }
    }
}