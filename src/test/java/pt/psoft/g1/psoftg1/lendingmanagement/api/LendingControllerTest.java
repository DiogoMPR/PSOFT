package pt.psoft.g1.psoftg1.lendingmanagement.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.services.*;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderService;
import pt.psoft.g1.psoftg1.shared.api.ListResponse;
import pt.psoft.g1.psoftg1.shared.services.ConcurrencyService;
import pt.psoft.g1.psoftg1.shared.services.Page;
import pt.psoft.g1.psoftg1.shared.services.SearchRequest;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.services.UserService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LendingControllerTest {

    @Mock private LendingService lendingService;
    @Mock private ReaderService readerService;
    @Mock private UserService userService;
    @Mock private ConcurrencyService concurrencyService;
    @Mock private LendingViewMapper lendingViewMapper;
    @Mock private Authentication authentication;
    @Mock private WebRequest webRequest;

    @InjectMocks
    private LendingController controller;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        ServletUriComponentsBuilder.fromUriString("http://localhost/api/lendings").build();
    }

    private void mockRequestContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/lendings");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Nested
    class OpaqueBoxTests {

        @Test
        void create_shouldReturnCreatedResponseWithBody() {
            mockRequestContext();
            CreateLendingRequest req = new CreateLendingRequest("isbn", "reader1");
            Lending lending = mock(Lending.class);
            when(lending.getLendingNumber()).thenReturn("2025/1");
            when(lending.getVersion()).thenReturn(1L);
            LendingView view = new LendingView();
            when(lendingService.create(req)).thenReturn(lending);
            when(lendingViewMapper.toLendingView(lending)).thenReturn(view);

            ResponseEntity<LendingView> response = controller.create(req);

            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(view, response.getBody());
            assertEquals("\"1\"", response.getHeaders().getETag());
            assertTrue(response.getHeaders().getLocation().toString().contains("2025/1"));
        }

        @Test
        void findByLendingNumber_shouldReturnLendingViewForLibrarian() {
            mockRequestContext();
            Lending lending = mock(Lending.class);
            when(lendingService.findByLendingNumber("2025/1")).thenReturn(Optional.of(lending));
            when(lending.getVersion()).thenReturn(2L);
            LendingView view = new LendingView();
            when(lendingViewMapper.toLendingView(lending)).thenReturn(view);

            User librarian = mock(Librarian.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(librarian);

            ResponseEntity<LendingView> response = controller.findByLendingNumber(authentication, 2025, 1);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(view, response.getBody());
            assertEquals("\"2\"", response.getHeaders().getETag());
        }

        @Test
        void findByLendingNumber_shouldReturnLendingViewForReaderWithPermission() {
            mockRequestContext();
            Lending lending = mock(Lending.class);
            ReaderDetails reader = mock(ReaderDetails.class);
            when(lendingService.findByLendingNumber("2025/1")).thenReturn(Optional.of(lending));
            when(lending.getVersion()).thenReturn(2L);
            when(lending.getReaderDetails()).thenReturn(reader);
            when(reader.getReaderNumber()).thenReturn("R1");
            LendingView view = new LendingView();
            when(lendingViewMapper.toLendingView(lending)).thenReturn(view);

            User user = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(user);
            when(user.getUsername()).thenReturn("readerUser");
            when(readerService.findByUsername("readerUser")).thenReturn(Optional.of(reader));

            ResponseEntity<LendingView> response = controller.findByLendingNumber(authentication, 2025, 1);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(view, response.getBody());
        }

        @Test
        void findByLendingNumber_shouldThrowAccessDeniedIfReaderDoesNotOwnLending() {
            Lending lending = mock(Lending.class);
            ReaderDetails lendingReader = mock(ReaderDetails.class);
            ReaderDetails loggedReader = mock(ReaderDetails.class);
            when(lendingService.findByLendingNumber("2025/1")).thenReturn(Optional.of(lending));
            when(lending.getReaderDetails()).thenReturn(lendingReader);
            when(lendingReader.getReaderNumber()).thenReturn("R1");
            when(loggedReader.getReaderNumber()).thenReturn("R2");

            User user = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(user);
            when(user.getUsername()).thenReturn("readerUser");
            when(readerService.findByUsername("readerUser")).thenReturn(Optional.of(loggedReader));

            assertThrows(AccessDeniedException.class, () ->
                    controller.findByLendingNumber(authentication, 2025, 1));
        }

        @Test
        void setLendingReturned_shouldReturnUpdatedLendingView() {
            when(webRequest.getHeader(ConcurrencyService.IF_MATCH)).thenReturn("1");
            when(concurrencyService.getVersionFromIfMatchHeader("1")).thenReturn(1L);

            Lending lending = mock(Lending.class);
            ReaderDetails reader = mock(ReaderDetails.class);
            when(lendingService.findByLendingNumber("2025/1")).thenReturn(Optional.of(lending));
            when(lending.getReaderDetails()).thenReturn(reader);
            when(reader.getReaderNumber()).thenReturn("R1");
            User user = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(user);
            when(user.getUsername()).thenReturn("readerUser");
            when(readerService.findByUsername("readerUser")).thenReturn(Optional.of(reader));

            Lending updatedLending = mock(Lending.class);
            when(updatedLending.getVersion()).thenReturn(3L);
            LendingView view = new LendingView();
            when(lendingService.setReturned(eq("2025/1"), any(), eq(1L))).thenReturn(updatedLending);
            when(lendingViewMapper.toLendingView(updatedLending)).thenReturn(view);

            SetLendingReturnedRequest req = new SetLendingReturnedRequest();
            ResponseEntity<LendingView> response = controller.setLendingReturned(webRequest, authentication, 2025, 1, req);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(view, response.getBody());
            assertEquals("\"3\"", response.getHeaders().getETag());
        }

        @Test
        void setLendingReturned_shouldThrowIfIfMatchMissing() {
            when(webRequest.getHeader(ConcurrencyService.IF_MATCH)).thenReturn(null);
            SetLendingReturnedRequest req = new SetLendingReturnedRequest();
            assertThrows(ResponseStatusException.class, () ->
                    controller.setLendingReturned(webRequest, authentication, 2025, 1, req));
        }

        @Test
        void getAvgDuration_shouldReturnView() {
            when(lendingService.getAverageDuration()).thenReturn(5.5);
            LendingsAverageDurationView view = new LendingsAverageDurationView();
            when(lendingViewMapper.toLendingsAverageDurationView(5.5)).thenReturn(view);

            ResponseEntity<LendingsAverageDurationView> response = controller.getAvgDuration();
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(view, response.getBody());
        }

        @Test
        void getOverdueLendings_shouldReturnListResponse() {
            Page page = new Page(1, 10);
            Lending lending = mock(Lending.class);
            when(lendingService.getOverdue(page)).thenReturn(List.of(lending));
            LendingView view = new LendingView();
            when(lendingViewMapper.toLendingView(List.of(lending))).thenReturn(List.of(view));

            ListResponse<LendingView> response = controller.getOverdueLendings(page);
            assertEquals(1, response.getItems().size());
        }

        @Test
        void getOverdueLendings_shouldThrowIfEmpty() {
            Page page = new Page(1, 10);
            when(lendingService.getOverdue(page)).thenReturn(List.of());
            assertThrows(NotFoundException.class, () -> controller.getOverdueLendings(page));
        }

        @Test
        void searchReaders_shouldReturnListResponse() {
            SearchLendingQuery query = new SearchLendingQuery();
            Page page = new Page(1, 10);
            Lending lending = mock(Lending.class);
            when(lendingService.searchLendings(page, query)).thenReturn(List.of(lending));
            LendingView view = new LendingView();
            when(lendingViewMapper.toLendingView(List.of(lending))).thenReturn(List.of(view));

            SearchRequest<SearchLendingQuery> req = new SearchRequest<>();
            req.setPage(page);
            req.setQuery(query);

            ListResponse<LendingView> response = controller.searchReaders(req);
            assertEquals(1, response.getItems().size());
        }
    }
}
