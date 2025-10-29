package pt.psoft.g1.psoftg1.shared.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrencyServiceTest {

    private final ConcurrencyService service = new ConcurrencyService();

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void getVersionFromIfMatchHeader_ShouldReturnParsedValue_WhenNoQuotes() {
            String header = "42";
            Long version = service.getVersionFromIfMatchHeader(header);
            assertEquals(42L, version, "Should correctly parse version without quotes");
        }

        @Test
        void getVersionFromIfMatchHeader_ShouldReturnParsedValue_WhenQuoted() {
            String header = "\"99\"";
            Long version = service.getVersionFromIfMatchHeader(header);
            assertEquals(99L, version, "Should correctly parse version when quoted");
        }

        @Test
        void getVersionFromIfMatchHeader_ShouldThrowException_WhenInvalidNumber() {
            String header = "\"abc\"";
            assertThrows(NumberFormatException.class, () -> service.getVersionFromIfMatchHeader(header),
                    "Should throw NumberFormatException for invalid numbers");
        }

        @Test
        void constant_ShouldBeIfMatch() {
            assertEquals("If-Match", ConcurrencyService.IF_MATCH,
                    "Constant IF_MATCH should have value 'If-Match'");
        }
    }
}