package pt.psoft.g1.psoftg1.lendingmanagement.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class CreateLendingRequestTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_shouldInitializeAllFieldsCorrectly() {
            CreateLendingRequest req = new CreateLendingRequest("1234567890", "reader001");
            assertEquals("1234567890", req.getIsbn());
            assertEquals("reader001", req.getReaderNumber());
        }

        @Test
        void setters_shouldModifyFieldsCorrectly() {
            CreateLendingRequest req = new CreateLendingRequest();
            req.setIsbn("0987654321");
            req.setReaderNumber("reader002");
            assertEquals("0987654321", req.getIsbn());
            assertEquals("reader002", req.getReaderNumber());
        }

        @Test
        void equalsAndHashCode_shouldWorkForSameValues() {
            CreateLendingRequest req1 = new CreateLendingRequest("1234567890", "reader001");
            CreateLendingRequest req2 = new CreateLendingRequest("1234567890", "reader001");
            assertEquals(req1, req2);
            assertEquals(req1.hashCode(), req2.hashCode());
        }

        @Test
        void equalsAndHashCode_shouldDifferForDifferentValues() {
            CreateLendingRequest req1 = new CreateLendingRequest("1234567890", "reader001");
            CreateLendingRequest req2 = new CreateLendingRequest("1234567890", "reader002");
            CreateLendingRequest req3 = new CreateLendingRequest("0987654321", "reader001");
            assertNotEquals(req1, req2);
            assertNotEquals(req1, req3);
            assertNotEquals(req2, req3);
        }

        @Test
        void toString_shouldContainFieldValues() {
            CreateLendingRequest req = new CreateLendingRequest("1234567890", "reader001");
            String str = req.toString();
            assertTrue(str.contains("1234567890"));
            assertTrue(str.contains("reader001"));
        }

        @Test
        void shouldHandleNullAndBlankFieldsGracefully() {
            CreateLendingRequest req = new CreateLendingRequest(null, null);
            assertNull(req.getIsbn());
            assertNull(req.getReaderNumber());

            req.setIsbn("");
            req.setReaderNumber(" ");
            assertEquals("", req.getIsbn());
            assertEquals(" ", req.getReaderNumber());
        }

        @Test
        void shouldAcceptMinAndMaxLengthValues() {
            String minIsbn = "1234567890";
            String maxIsbn = "1234567890123";
            String minReader = "reader";
            String maxReader = "reader1234567890";
            CreateLendingRequest req = new CreateLendingRequest(minIsbn, minReader);
            assertEquals(minIsbn, req.getIsbn());
            assertEquals(minReader, req.getReaderNumber());
            req.setIsbn(maxIsbn);
            req.setReaderNumber(maxReader);
            assertEquals(maxIsbn, req.getIsbn());
            assertEquals(maxReader, req.getReaderNumber());
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        @Test
        void allFieldsShouldBePresentAndAccessible() throws Exception {
            CreateLendingRequest req = new CreateLendingRequest("isbn", "reader");
            Field isbnField = CreateLendingRequest.class.getDeclaredField("isbn");
            Field readerField = CreateLendingRequest.class.getDeclaredField("readerNumber");
            isbnField.setAccessible(true);
            readerField.setAccessible(true);
            assertEquals("isbn", isbnField.get(req));
            assertEquals("reader", readerField.get(req));
        }

        @Test
        void canSetFieldsToNullViaReflection() throws Exception {
            CreateLendingRequest req = new CreateLendingRequest("isbn", "reader");
            Field isbnField = CreateLendingRequest.class.getDeclaredField("isbn");
            Field readerField = CreateLendingRequest.class.getDeclaredField("readerNumber");
            isbnField.setAccessible(true);
            readerField.setAccessible(true);
            isbnField.set(req, null);
            readerField.set(req, null);
            assertNull(req.getIsbn());
            assertNull(req.getReaderNumber());
        }
    }
}
