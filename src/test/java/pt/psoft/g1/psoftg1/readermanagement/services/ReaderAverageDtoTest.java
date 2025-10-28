package pt.psoft.g1.psoftg1.readermanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ReaderAverageDto}.
 *
 * <p>
 * These are opaque-box tests focusing on external behavior,
 * ensuring that getters, setters, and default states behave as expected.
 * </p>
 */
class ReaderAverageDtoTest {

    private ReaderAverageDto dto;

    @BeforeEach
    void setUp() {
        dto = new ReaderAverageDto();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void testDefaultValues_AreNull() {
            assertNull(dto.getReaderView());
            assertNull(dto.getLendingCount());
        }

        @Test
        void testSettersAndGetters_WorkCorrectly() {
            ReaderDetails reader = new ReaderDetails();
            dto.setReaderView(reader);
            dto.setLendingCount(10L);

            assertEquals(reader, dto.getReaderView());
            assertEquals(10L, dto.getLendingCount());
        }

        @Test
        void testEqualityAndHashCode_WorkForSameValues() {
            ReaderDetails reader = new ReaderDetails();
            ReaderAverageDto dto1 = new ReaderAverageDto();
            ReaderAverageDto dto2 = new ReaderAverageDto();

            dto1.setReaderView(reader);
            dto1.setLendingCount(5L);
            dto2.setReaderView(reader);
            dto2.setLendingCount(5L);

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        @Test
        void testNotEquals_WhenDifferentLendingCount() {
            ReaderDetails reader = new ReaderDetails();
            ReaderAverageDto dto1 = new ReaderAverageDto();
            ReaderAverageDto dto2 = new ReaderAverageDto();

            dto1.setReaderView(reader);
            dto1.setLendingCount(5L);
            dto2.setReaderView(reader);
            dto2.setLendingCount(10L);

            assertNotEquals(dto1, dto2);
        }

        @Test
        void testToStringContainsExpectedFields() {
            ReaderDetails reader = new ReaderDetails();
            dto.setReaderView(reader);
            dto.setLendingCount(12L);

            String output = dto.toString();
            assertTrue(output.contains("readerView"));
            assertTrue(output.contains("lendingCount"));
        }
    }
}