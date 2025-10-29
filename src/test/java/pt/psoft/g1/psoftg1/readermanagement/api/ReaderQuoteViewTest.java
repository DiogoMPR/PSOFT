package pt.psoft.g1.psoftg1.readermanagement.api;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ReaderQuoteView}.
 * <p>
 * These opaque-box tests focus solely on the external behavior of the class
 * without inspecting its internal implementation. The goal is to verify
 * that the public API (getters, setters, equals, hashCode, toString)
 * behaves correctly.
 * </p>
 */
class ReaderQuoteViewTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that the quote field can be set and retrieved correctly.
         */
        @Test
        void shouldSetAndGetQuoteCorrectly() {
            ReaderQuoteView view = new ReaderQuoteView();
            view.setQuote("Reading is dreaming with open eyes.");

            assertEquals("Reading is dreaming with open eyes.", view.getQuote(),
                    "Expected quote to match the set value");
        }

        /**
         * Ensures that two instances with identical data are equal.
         */
        @Test
        void shouldBeEqualWhenFieldsMatch() {
            ReaderQuoteView view1 = new ReaderQuoteView();
            view1.setQuote("Books are uniquely portable magic.");

            ReaderQuoteView view2 = new ReaderQuoteView();
            view2.setQuote("Books are uniquely portable magic.");

            assertEquals(view1, view2, "Expected objects with identical quotes to be equal");
            assertEquals(view1.hashCode(), view2.hashCode(),
                    "Expected equal objects to have the same hash code");
        }

        /**
         * Ensures that instances with different quotes are not equal.
         */
        @Test
        void shouldNotBeEqualWhenQuotesDiffer() {
            ReaderQuoteView view1 = new ReaderQuoteView();
            view1.setQuote("So many books, so little time.");

            ReaderQuoteView view2 = new ReaderQuoteView();
            view2.setQuote("A reader lives a thousand lives before he dies.");

            assertNotEquals(view1, view2, "Expected different quotes to produce unequal objects");
        }

        /**
         * Ensures that equals() properly distinguishes between null and non-null comparisons.
         */
        @Test
        void shouldNotBeEqualToNullOrDifferentType() {
            ReaderQuoteView view = new ReaderQuoteView();
            view.setQuote("Knowledge is power.");

            assertNotEquals(view, null, "Expected object not to be equal to null");
            assertNotEquals(view, "some string", "Expected object not to be equal to another type");
        }

        /**
         * Ensures that toString() contains the field name 'quote' for readability.
         */
        @Test
        void shouldIncludeQuoteFieldInToString() {
            ReaderQuoteView view = new ReaderQuoteView();
            view.setQuote("Words are, in my not-so-humble opinion, our most inexhaustible source of magic.");

            String result = view.toString();

            assertTrue(result.contains("quote"), "Expected toString() to include 'quote'");
            assertTrue(result.contains("Words are"), "Expected toString() to include the quote text");
        }

        /**
         * Ensures that the class handles null quotes safely.
         */
        @Test
        void shouldHandleNullQuoteGracefully() {
            ReaderQuoteView view = new ReaderQuoteView();
            view.setQuote(null);

            assertNull(view.getQuote(), "Expected quote to remain null");
            assertDoesNotThrow(() -> view.toString(),
                    "Expected toString() to handle null values safely");
        }
    }
}