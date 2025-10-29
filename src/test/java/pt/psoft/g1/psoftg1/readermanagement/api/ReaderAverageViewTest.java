package pt.psoft.g1.psoftg1.readermanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ReaderAverageView}.
 * <p>
 * This class verifies the correct behavior of the {@code ReaderAverageView} data model,
 * ensuring that its getter and setter methods work as expected and that null values
 * are handled properly.
 * </p>
 */
class ReaderAverageViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that the {@link ReaderAverageView} object correctly stores and returns
         * assigned values for {@code readerView} and {@code lendingCount}.
         */
        @Test
        void shouldInitializeReaderAverageViewWithValues() {
            ReaderView mockReaderView = new ReaderView();
            ReaderAverageView view = new ReaderAverageView();
            view.setReaderView(mockReaderView);
            view.setLendingCount(5L);

            assertEquals(mockReaderView, view.getReaderView(),
                    "Expected readerView to be correctly assigned.");
            assertEquals(5L, view.getLendingCount(),
                    "Expected lendingCount to be correctly assigned.");
        }

        /**
         * Verifies that {@link ReaderAverageView} allows {@code lendingCount} to be null
         * and correctly returns {@code null} when no value has been assigned.
         */
        @Test
        void shouldAllowNullLendingCount() {
            ReaderAverageView view = new ReaderAverageView();
            view.setLendingCount(null);

            assertNull(view.getLendingCount(),
                    "Expected lendingCount to be null when not assigned.");
        }
    }
}