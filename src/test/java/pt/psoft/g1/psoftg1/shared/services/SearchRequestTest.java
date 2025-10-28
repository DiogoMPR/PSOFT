package pt.psoft.g1.psoftg1.shared.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchRequestTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_ShouldAssignValuesCorrectly() {
            Page page = new Page(1, 10);
            String query = "test query";

            SearchRequest<String> searchRequest = new SearchRequest<>(page, query);

            assertEquals(page, searchRequest.getPage(), "Page should be assigned correctly in constructor");
            assertEquals(query, searchRequest.getQuery(), "Query should be assigned correctly in constructor");
        }

        @Test
        void noArgsConstructor_ShouldCreateEmptyObject() {
            SearchRequest<String> searchRequest = new SearchRequest<>();

            assertNull(searchRequest.getPage(), "Page should be null when using no-args constructor");
            assertNull(searchRequest.getQuery(), "Query should be null when using no-args constructor");
        }

        @Test
        void settersAndGetters_ShouldWorkCorrectly() {
            Page page = new Page(2, 5);
            String query = "another test";

            SearchRequest<String> searchRequest = new SearchRequest<>();
            searchRequest.setPage(page);
            searchRequest.setQuery(query);

            assertEquals(page, searchRequest.getPage(), "Getter should return the same Page object set by setter");
            assertEquals(query, searchRequest.getQuery(), "Getter should return the same Query object set by setter");
        }

        @Test
        void toString_ShouldContainFieldValues() {
            Page page = new Page(3, 15);
            String query = "find items";

            SearchRequest<String> searchRequest = new SearchRequest<>(page, query);
            String result = searchRequest.toString();

            assertTrue(result.contains("page="), "toString() should contain 'page='");
            assertTrue(result.contains("query="), "toString() should contain 'query='");
            assertTrue(result.contains("find items"), "toString() should include the query value");
        }

        @Test
        void equalsAndHashCode_ShouldBeBasedOnFields() {
            Page page1 = new Page(1, 10);
            Page page2 = new Page(1, 10);

            SearchRequest<String> req1 = new SearchRequest<>(page1, "query");
            SearchRequest<String> req2 = new SearchRequest<>(page2, "query");

            assertEquals(req1, req2, "Objects with same values should be equal");
            assertEquals(req1.hashCode(), req2.hashCode(), "Equal objects should have same hash code");
        }
    }
}