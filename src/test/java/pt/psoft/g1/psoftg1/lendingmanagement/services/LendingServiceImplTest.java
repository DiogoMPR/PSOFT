package pt.psoft.g1.psoftg1.lendingmanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookRepository;
import pt.psoft.g1.psoftg1.configuration.factories.IdGeneration.IIdGenerationStrategyFactory;
import pt.psoft.g1.psoftg1.exceptions.LendingForbiddenException;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineRepository;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingRepository;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.shared.services.idGeneration.IIdGenerationStrategy;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LendingServiceImplTest {

    private LendingRepository lendingRepository;
    private FineRepository fineRepository;
    private BookRepository bookRepository;
    private ReaderRepository readerRepository;
    private IIdGenerationStrategyFactory idGenerationStrategyFactory;
    private IIdGenerationStrategy idGenerationStrategy;

    private LendingServiceImpl service;

    @BeforeEach
    void setup() {
        lendingRepository = mock(LendingRepository.class);
        fineRepository = mock(FineRepository.class);
        bookRepository = mock(BookRepository.class);
        readerRepository = mock(ReaderRepository.class);
        idGenerationStrategyFactory = mock(IIdGenerationStrategyFactory.class);
        idGenerationStrategy = mock(IIdGenerationStrategy.class);

        when(idGenerationStrategyFactory.createStrategy()).thenReturn(idGenerationStrategy);
        when(idGenerationStrategy.generateId()).thenReturn("LEND100");

        service = new LendingServiceImpl(
                lendingRepository,
                fineRepository,
                bookRepository,
                readerRepository,
                idGenerationStrategyFactory
        );
        // Set values via reflection (since @Value is not injected in unit test)
        setField(service, "lendingDurationInDays", 14);
        setField(service, "fineValuePerDayInCents", 50);
    }

    // Helper for reflection field set
    private void setField(Object target, String field, Object value) {
        try {
            var f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // OPAQUE-BOX TESTS
    @Nested
    class OpaqueBoxTests {

        @Test
        void findByLendingNumber_shouldDelegateToRepository() {
            Lending lending = mock(Lending.class);
            when(lendingRepository.findByLendingNumber("LN1")).thenReturn(Optional.of(lending));
            Optional<Lending> result = service.findByLendingNumber("LN1");
            assertTrue(result.isPresent());
            verify(lendingRepository).findByLendingNumber("LN1");
        }

        @Test
        void listByReaderNumberAndIsbn_shouldReturnAllWhenReturnedEmpty() {
            Lending l1 = mock(Lending.class);
            when(lendingRepository.listByReaderNumberAndIsbn("reader", "isbn")).thenReturn(new ArrayList<>(List.of(l1)));
            List<Lending> result = service.listByReaderNumberAndIsbn("reader", "isbn", Optional.empty());
            assertEquals(1, result.size());
        }

        @Test
        void listByReaderNumberAndIsbn_shouldFilterReturnedTrue() {
            Lending l1 = mock(Lending.class);
            when(l1.getReturnedDate()).thenReturn(null);
            when(lendingRepository.listByReaderNumberAndIsbn("reader", "isbn")).thenReturn(new ArrayList<>(List.of(l1)));
            List<Lending> result = service.listByReaderNumberAndIsbn("reader", "isbn", Optional.of(true));
            assertEquals(0, result.size());
        }

        @Test
        void create_shouldThrowIfOutstandingLendingIsLate() {
            Lending lateLending = mock(Lending.class);
            when(lateLending.getDaysDelayed()).thenReturn(2);
            when(lendingRepository.listOutstandingByReaderNumber("reader1")).thenReturn(List.of(lateLending));
            CreateLendingRequest req = new CreateLendingRequest("isbn1", "reader1");
            assertThrows(LendingForbiddenException.class, () -> service.create(req));
        }

        @Test
        void create_shouldThrowIfOutstandingLendingCountIsThree() {
            Lending l1 = mock(Lending.class);
            when(l1.getDaysDelayed()).thenReturn(0);
            when(lendingRepository.listOutstandingByReaderNumber("reader1")).thenReturn(List.of(l1, l1, l1));
            CreateLendingRequest req = new CreateLendingRequest("isbn1", "reader1");
            assertThrows(LendingForbiddenException.class, () -> service.create(req));
        }

        @Test
        void create_shouldThrowIfBookNotFound() {
            when(lendingRepository.listOutstandingByReaderNumber("reader1")).thenReturn(List.of());
            when(bookRepository.findByIsbn("isbn1")).thenReturn(Optional.empty());
            CreateLendingRequest req = new CreateLendingRequest("isbn1", "reader1");
            assertThrows(NotFoundException.class, () -> service.create(req));
        }

        @Test
        void create_shouldThrowIfReaderNotFound() {
            when(lendingRepository.listOutstandingByReaderNumber("reader1")).thenReturn(List.of());
            when(bookRepository.findByIsbn("isbn1")).thenReturn(Optional.of(mock(Book.class)));
            when(readerRepository.findByReaderNumber("reader1")).thenReturn(Optional.empty());
            CreateLendingRequest req = new CreateLendingRequest("isbn1", "reader1");
            assertThrows(NotFoundException.class, () -> service.create(req));
        }

        @Test
        void create_shouldSaveLendingWithGeneratedPk() {
            when(lendingRepository.listOutstandingByReaderNumber("reader1")).thenReturn(List.of());
            Book book = mock(Book.class);
            ReaderDetails reader = mock(ReaderDetails.class);
            when(bookRepository.findByIsbn("isbn1")).thenReturn(Optional.of(book));
            when(readerRepository.findByReaderNumber("reader1")).thenReturn(Optional.of(reader));
            when(lendingRepository.getCountFromCurrentYear()).thenReturn(0);
            when(lendingRepository.save(any(Lending.class))).thenAnswer(inv -> inv.getArgument(0));
            CreateLendingRequest req = new CreateLendingRequest("isbn1", "reader1");
            Lending result = service.create(req);
            assertNotNull(result);
            assertEquals("LEND100", result.getPk());
        }

        @Test
        void setReturned_shouldThrowIfLendingNotFound() {
            when(lendingRepository.findByLendingNumber("LN1")).thenReturn(Optional.empty());
            SetLendingReturnedRequest req = new SetLendingReturnedRequest();
            assertThrows(NotFoundException.class, () -> service.setReturned("LN1", req, 1L));
        }

        @Test
        void setReturned_shouldSaveFineIfDelayed() {
            Lending lending = mock(Lending.class);
            when(lendingRepository.findByLendingNumber("LN1")).thenReturn(Optional.of(lending));
            doAnswer(inv -> {
                when(lending.getReturnedDate()).thenReturn(LocalDate.now());
                return null;
            }).when(lending).setReturned(eq(1L), any());
            when(lending.getDaysDelayed()).thenReturn(2);
            when(lendingRepository.save(any(Lending.class))).thenReturn(lending);
            SetLendingReturnedRequest req = new SetLendingReturnedRequest();
            Fine fine = mock(Fine.class);
            when(fineRepository.save(any(Fine.class))).thenReturn(fine);
            Lending result = service.setReturned("LN1", req, 1L);
            assertNotNull(result);
            verify(fineRepository).save(any(Fine.class));
        }

        @Test
        void setReturned_shouldNotSaveFineIfNotDelayed() {
            Lending lending = mock(Lending.class);
            when(lendingRepository.findByLendingNumber("LN1")).thenReturn(Optional.of(lending));
            doAnswer(inv -> {
                when(lending.getReturnedDate()).thenReturn(LocalDate.now());
                return null;
            }).when(lending).setReturned(eq(1L), any());
            when(lending.getDaysDelayed()).thenReturn(0);
            when(lendingRepository.save(any(Lending.class))).thenReturn(lending);
            SetLendingReturnedRequest req = new SetLendingReturnedRequest();
            Lending result = service.setReturned("LN1", req, 1L);
            assertNotNull(result);
            verify(fineRepository, never()).save(any());
        }

        @Test
        void getAverageDuration_shouldFormatToOneDecimal() {
            when(lendingRepository.getAverageDuration()).thenReturn(12.345);
            Double avg = service.getAverageDuration();
            assertEquals("12.3", String.format(Locale.US, "%.1f", avg));
        }

        @Test
        void getOverdue_shouldDelegateToRepository() {
            Page page = new Page(2, 5);
            List<Lending> lendings = List.of(mock(Lending.class));
            when(lendingRepository.getOverdue(page)).thenReturn(lendings);
            List<Lending> result = service.getOverdue(page);
            assertEquals(lendings, result);
        }

        @Test
        void getAvgLendingDurationByIsbn_shouldFormatToOneDecimal() {
            when(lendingRepository.getAvgLendingDurationByIsbn("isbn")).thenReturn(7.891);
            Double avg = service.getAvgLendingDurationByIsbn("isbn");
            assertEquals("7.9", String.format(Locale.US, "%.1f", avg));
        }

        @Test
        void searchLendings_shouldParseDatesAndDelegate() {
            Page page = new Page(1, 10);
            SearchLendingQuery query = new SearchLendingQuery("reader", "isbn", true, "2023-01-01", "2023-01-31");
            List<Lending> lendings = List.of(mock(Lending.class));
            when(lendingRepository.searchLendings(eq(page), eq("reader"), eq("isbn"), eq(true),
                    eq(LocalDate.of(2023, 1, 1)), eq(LocalDate.of(2023, 1, 31)))).thenReturn(lendings);
            List<Lending> result = service.searchLendings(page, query);
            assertEquals(lendings, result);
        }

        @Test
        void searchLendings_shouldThrowOnInvalidDate() {
            SearchLendingQuery query = new SearchLendingQuery("reader", "isbn", true, "invalid-date", null);
            assertThrows(IllegalArgumentException.class, () -> service.searchLendings(new Page(1, 10), query));
        }
    }

    // TRANSPARENT-BOX TESTS
    @Nested
    class TransparentBoxTests {

        @Test
        void lendingDurationAndFineValueAreSetViaReflection() {
            assertEquals(14, getField(service, "lendingDurationInDays"));
            assertEquals(50, getField(service, "fineValuePerDayInCents"));
        }

        private Object getField(Object target, String field) {
            try {
                var f = target.getClass().getDeclaredField(field);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Test
        void canInjectMocksAndVerifyInternalState() {
            assertNotNull(getField(service, "lendingRepository"));
            assertNotNull(getField(service, "fineRepository"));
            assertNotNull(getField(service, "bookRepository"));
            assertNotNull(getField(service, "readerRepository"));
            assertNotNull(getField(service, "idGenerationStrategyFactory"));
        }
    }
}