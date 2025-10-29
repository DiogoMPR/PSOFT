package pt.psoft.g1.psoftg1.readermanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Opaque-box tests for {@link ReaderLendingsAvgPerMonthDto}.
 *
 * These tests focus on verifying the external behavior (public API) of the class,
 * such as constructor behavior, getters, setters, equality, and toString.
 */
class ReaderLendingsAvgPerMonthDtoTest {

    private ReaderLendingsAvgPerMonthDto dto;

    @BeforeEach
    void setUp() {
        dto = new ReaderLendingsAvgPerMonthDto(2025, 10, List.of());
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {
        @Test
        void testAllArgsConstructor_SetsFieldsCorrectly() {
            ReaderAverageDto avg = new ReaderAverageDto();
            List<ReaderAverageDto> averages = List.of(avg);
            ReaderLendingsAvgPerMonthDto dto2 = new ReaderLendingsAvgPerMonthDto(2024, 5, averages);

            assertEquals(2024, dto2.getYear());
            assertEquals(5, dto2.getMonth());
            assertEquals(averages, dto2.getDurationAverages());
        }

        @Test
        void testSettersAndGetters_WorkCorrectly() {
            ReaderAverageDto avg = new ReaderAverageDto();
            List<ReaderAverageDto> averages = List.of(avg);

            dto.setYear(2026);
            dto.setMonth(3);
            dto.setDurationAverages(averages);

            assertEquals(2026, dto.getYear());
            assertEquals(3, dto.getMonth());
            assertEquals(averages, dto.getDurationAverages());
        }

        @Test
        void testEqualsAndHashCode_ForSameValues() {
            List<ReaderAverageDto> averages = List.of();
            ReaderLendingsAvgPerMonthDto dto1 = new ReaderLendingsAvgPerMonthDto(2025, 10, averages);
            ReaderLendingsAvgPerMonthDto dto2 = new ReaderLendingsAvgPerMonthDto(2025, 10, averages);

            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        @Test
        void testNotEquals_ForDifferentValues() {
            ReaderLendingsAvgPerMonthDto dto1 = new ReaderLendingsAvgPerMonthDto(2025, 10, List.of());
            ReaderLendingsAvgPerMonthDto dto2 = new ReaderLendingsAvgPerMonthDto(2024, 11, List.of());

            assertNotEquals(dto1, dto2);
        }

        @Test
        void testToStringContainsFieldNames() {
            String result = dto.toString();
            assertTrue(result.contains("year"));
            assertTrue(result.contains("month"));
            assertTrue(result.contains("durationAverages"));
        }
    }
}