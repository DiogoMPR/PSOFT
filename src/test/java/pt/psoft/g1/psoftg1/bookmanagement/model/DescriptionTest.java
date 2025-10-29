package pt.psoft.g1.psoftg1.bookmanagement.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional Transparent-Box Tests for Description (Value Object)
 */
@DisplayName("Description - Transparent-Box Domain Tests")
class DescriptionTest {

    @Nested
    @DisplayName("Creation and Validation")
    class CreationAndValidation {

        @Test
        @DisplayName("Should accept null -> stored as null")
        void nullDescriptionBecomesNull() {
            Description d = new Description(null);
            assertNull(d.toString());
        }

        @Test
        @DisplayName("Should accept blank -> stored as null")
        void blankBecomesNull() {
            Description d1 = new Description("");
            Description d2 = new Description("   ");
            assertNull(d1.toString());
            assertNull(d2.toString());
        }

        @Test
        @DisplayName("Should accept max length 4096")
        void maxLengthOk() {
            String s = "A".repeat(4096);
            Description d = new Description(s);
            assertEquals(4096, d.toString().length());
        }

        @Test
        @DisplayName("Should reject >4096 chars")
        void tooLongReject() {
            String s = "A".repeat(4097);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new Description(s));
            assertTrue(ex.getMessage().contains("4096"));
        }

        @Test
        @DisplayName("Should sanitize HTML (remove scripts)")
        void sanitizeHtml() {
            String html = "<script>alert('x')</script>Hello <b>world</b>";
            Description d = new Description(html);
            String out = d.toString();
            assertNotNull(out);
            assertFalse(out.toLowerCase().contains("<script"));
            assertTrue(out.toLowerCase().contains("hello"));
        }

        @Test
        @DisplayName("Should keep emoji (or encode)")
        void emojiHandling() {
            Description d = new Description("Party 🎉 tonight");
            String out = d.toString();
            assertTrue(out.contains("🎉") || out.contains("&#x1f389;"));
        }

    }

    @Nested
    @DisplayName("Mutation")
    class Mutation {

        @Test
        @DisplayName("setDescription should update value")
        void setUpdates() {
            Description d = new Description("A");
            d.setDescription("B");
            assertEquals("B", d.toString());
            d.setDescription("   ");
            assertNull(d.toString());
        }
    }
}