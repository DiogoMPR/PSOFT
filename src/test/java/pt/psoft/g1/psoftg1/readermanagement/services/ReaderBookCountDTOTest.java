package pt.psoft.g1.psoftg1.readermanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Opaque-box tests for {@link ReaderBookCountDTO}.
 *
 * These tests focus only on verifying the external behavior of the class,
 * such as getters, setters, equality, and toString, without accessing or
 * assuming knowledge of internal implementation details.
 */
class ReaderBookCountDTOTest {

    private ReaderBookCountDTO dto;

    @BeforeEach
    void setUp() {
        dto = new ReaderBookCountDTO();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void testDefaultConstructor_InitializesWithNullAndZero() {
            assertNull(dto.getReaderDetails());
            assertEquals(0, dto.getLendingCount());
        }

        @Test
        void testAllArgsConstructor_SetsFieldsCorrectly() {
            ReaderDetails reader = new ReaderDetails();
            ReaderBookCountDTO dto2 = new ReaderBookCountDTO(reader, 7L);

            assertEquals(reader, dto2.getReaderDetails());
            assertEquals(7L, dto2.getLendingCount());
        }

        @Test
        void testSettersAndGetters_WorkProperly() {
            ReaderDetails reader = new ReaderDetails();
            dto.setReaderDetails(reader);
            dto.setLendingCount(15L);

            assertEquals(reader, dto.getReaderDetails());
            assertEquals(15L, dto.getLendingCount());
        }

        @Test
        void testEqualsAndHashCode_ForSameValues() {
            ReaderDetails reader = new ReaderDetails();
            ReaderBookCountDTO dto1 = new ReaderBookCountDTO(reader, 10L);
            ReaderBookCountDTO dto2 = new ReaderBookCountDTO(reader, 10L);

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        @Test
        void testNotEquals_ForDifferentValues() {
            ReaderDetails reader = new ReaderDetails();
            ReaderBookCountDTO dto1 = new ReaderBookCountDTO(reader, 5L);
            ReaderBookCountDTO dto2 = new ReaderBookCountDTO(reader, 20L);

            assertNotEquals(dto1, dto2);
        }

        @Test
        void testToStringContainsFieldNames() {
            ReaderDetails reader = new ReaderDetails();
            dto.setReaderDetails(reader);
            dto.setLendingCount(25L);

            String result = dto.toString();

            assertTrue(result.contains("readerDetails"));
            assertTrue(result.contains("lendingCount"));
        }
    }
}