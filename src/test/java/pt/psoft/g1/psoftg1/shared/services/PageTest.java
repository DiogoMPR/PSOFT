package pt.psoft.g1.psoftg1.shared.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PageTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void allArgsConstructor_ShouldSetFieldsCorrectly() {
            Page page = new Page(3, 25);

            assertEquals(3, page.getNumber(), "Page number should be set correctly by constructor");
            assertEquals(25, page.getLimit(), "Limit should be set correctly by constructor");
        }

        @Test
        void noArgsConstructor_ShouldUseDefaultValues() {
            Page page = new Page();

            assertEquals(1, page.getNumber(), "Default page number should be 1");
            assertEquals(10, page.getLimit(), "Default limit should be 10");
        }

        @Test
        void settersAndGetters_ShouldWorkCorrectly() {
            Page page = new Page();
            page.setNumber(2);
            page.setLimit(50);

            assertEquals(2, page.getNumber(), "Getter should return the same page number set by setter");
            assertEquals(50, page.getLimit(), "Getter should return the same limit set by setter");
        }

        @Test
        void toString_ShouldIncludeFieldValues() {
            Page page = new Page(4, 30);
            String result = page.toString();

            assertTrue(result.contains("number=4"), "toString() should include the page number");
            assertTrue(result.contains("limit=30"), "toString() should include the limit value");
        }

        @Test
        void equalsAndHashCode_ShouldBeBasedOnFields() {
            Page page1 = new Page(2, 20);
            Page page2 = new Page(2, 20);

            assertEquals(page1, page2, "Objects with same number and limit should be equal");
            assertEquals(page1.hashCode(), page2.hashCode(), "Equal objects should have same hash code");
        }

        @Test
        void equals_ShouldReturnFalseForDifferentValues() {
            Page page1 = new Page(1, 10);
            Page page2 = new Page(2, 10);

            assertNotEquals(page1, page2, "Pages with different numbers should not be equal");
        }
    }
}