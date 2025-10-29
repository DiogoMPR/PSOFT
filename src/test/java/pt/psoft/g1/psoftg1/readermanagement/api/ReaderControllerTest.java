package pt.psoft.g1.psoftg1.readermanagement.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import pt.psoft.g1.psoftg1.exceptions.NotFoundException;
import pt.psoft.g1.psoftg1.lendingmanagement.api.LendingViewMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.services.LendingService;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.services.ReaderService;
import pt.psoft.g1.psoftg1.shared.model.Photo;
import pt.psoft.g1.psoftg1.shared.services.ConcurrencyService;
import pt.psoft.g1.psoftg1.shared.services.FileStorageService;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.services.UserService;

import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ReaderController}.
 * <p>
 * This class validates the correct behavior of {@code ReaderController}, which
 * handles REST API operations for managing readers and their related data.
 * </p>
 */
class ReaderControllerTest {

    @Mock
    private ReaderService readerService;

    @Mock
    private UserService userService;

    @Mock
    private ReaderViewMapper readerViewMapper;

    @Mock
    private LendingService lendingService;

    @Mock
    private LendingViewMapper lendingViewMapper;

    @Mock
    private ConcurrencyService concurrencyService;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private pt.psoft.g1.psoftg1.external.service.events.IEventsApiService eventsApiService;

    @InjectMocks
    private ReaderController readerController;

    @Mock
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Ensures that when an authenticated Reader requests their own data,
         * the controller returns an OK response with the expected reader view.
         */


        @Test
        void shouldReturnReaderDetailsForAuthenticatedReader() {
            // Arrange
            User mockUser = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(mockUser);
            when(mockUser.getUsername()).thenReturn("john_doe");

            ReaderDetails readerDetails = mock(ReaderDetails.class);
            when(readerService.findByUsername("john_doe")).thenReturn(Optional.of(readerDetails));
            when(readerDetails.getVersion()).thenReturn(1L);
            when(readerViewMapper.toReaderView(readerDetails)).thenReturn(new ReaderView());

            // Act
            ResponseEntity<?> response = readerController.getData(authentication);

            // Assert
            assertNotNull(response, "Expected non-null response");
            assertEquals(200, response.getStatusCodeValue(), "Expected HTTP 200 OK");
            verify(readerService, times(1)).findByUsername("john_doe");
        }

        /**
         * Ensures that a NotFoundException is thrown when the reader cannot be found.
         */
        @Test
        void shouldThrowNotFoundWhenReaderNotExists() {
            // Arrange
            User mockUser = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(mockUser);
            when(mockUser.getUsername()).thenReturn("unknown_user");
            when(readerService.findByUsername("unknown_user")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class, () -> readerController.getData(authentication));
            verify(readerService, times(1)).findByUsername("unknown_user");
        }

        /**
         * Ensures that when a Librarian is authenticated, the controller
         * returns all readers successfully.
         */
        @Test
        void shouldReturnAllReadersForLibrarian() {
            // Arrange
            Librarian librarian = mock(Librarian.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(librarian);

            ReaderDetails reader = mock(ReaderDetails.class);
            when(readerService.findAll()).thenReturn(List.of(reader));
            when(readerViewMapper.toReaderView(anyList())).thenReturn(List.of(new ReaderView()));

            // Act
            ResponseEntity<?> response = readerController.getData(authentication);

            // Assert
            assertNotNull(response, "Expected non-null response");
            assertEquals(200, response.getStatusCodeValue(), "Expected HTTP 200 OK");
            verify(readerService, times(1)).findAll();
        }

        /**
         * Ensures that when no photo exists for a reader, the controller returns 404.
         */
        @Test
        void shouldReturnNotFoundWhenPhotoDoesNotExist() {
            // Arrange
            User mockUser = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(mockUser);
            when(mockUser.getUsername()).thenReturn("john_doe");

            ReaderDetails readerDetails = mock(ReaderDetails.class);
            when(readerService.findByUsername("john_doe")).thenReturn(Optional.of(readerDetails));
            when(readerDetails.getPhoto()).thenReturn(null);

            // Act & Assert
            ResponseEntity<byte[]> response = readerController.getReaderOwnPhoto(authentication);
            assertEquals(404, response.getStatusCodeValue(), "Expected 404 Not Found when reader has no photo");
        }

        /** Ensures the controller returns OK with empty body when photo file returns null bytes. */
        @Test
        void shouldReturnOkWithEmptyBodyWhenFileContentIsNull() {
            User mockUser = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(mockUser);
            when(mockUser.getUsername()).thenReturn("john_doe");

            ReaderDetails readerDetails = mock(ReaderDetails.class);
            String photoFileName = "photo.png";
            Photo mockPhoto = new Photo(Paths.get(photoFileName));
            when(readerDetails.getPhoto()).thenReturn(mockPhoto);
            when(readerService.findByUsername("john_doe")).thenReturn(Optional.of(readerDetails));
            when(fileStorageService.getFile(photoFileName)).thenReturn(null);

            ResponseEntity<byte[]> response = readerController.getReaderOwnPhoto(authentication);

            assertEquals(200, response.getStatusCodeValue());
            assertNull(response.getBody());
        }

        /**
         * Ensures that a reader’s photo is returned correctly as a byte array.
         */
        @Test
        void shouldReturnReaderPhotoWhenExists() {
            // Arrange
            User mockUser = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(mockUser);
            when(mockUser.getUsername()).thenReturn("john_doe");

            ReaderDetails readerDetails = mock(ReaderDetails.class);
            String photoFileName = "photoTest.jpg";
            Photo mockPhoto = new Photo(Paths.get(photoFileName));
            when(readerDetails.getPhoto()).thenReturn(mockPhoto);
            when(readerService.findByUsername("john_doe")).thenReturn(Optional.of(readerDetails));

            byte[] expectedData = {1, 2, 3};
            when(fileStorageService.getFile(photoFileName)).thenReturn(expectedData);
            when(fileStorageService.getExtension(photoFileName)).thenReturn(Optional.of("jpg"));

            // Act
            ResponseEntity<byte[]> response = readerController.getReaderOwnPhoto(authentication);

            // Assert
            assertNotNull(response.getBody(), "Expected non-null photo data");
            assertArrayEquals(expectedData, response.getBody(), "Expected same photo content");
            assertEquals(200, response.getStatusCodeValue(), "Expected HTTP 200 OK");
            verify(fileStorageService, times(1)).getFile(photoFileName);
        }

        /**
         * Ensures the controller returns OK with an empty list when there are no readers.
         */
        @Test
        void shouldReturnEmptyListForLibrarianWhenNoReadersExist() {
            Librarian librarian = mock(Librarian.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(librarian);
            when(readerService.findAll()).thenReturn(List.of());
            when(readerViewMapper.toReaderView(anyList())).thenReturn(List.of());

            ResponseEntity<?> response = readerController.getData(authentication);
            assertEquals(200, response.getStatusCodeValue(), "Expected HTTP 200 OK");
            verify(readerService, times(1)).findAll();
        }

        /** Ensures successful deletion of an existing reader photo. */
        @Test
        void shouldDeleteReaderPhotoSuccessfully() {
            User mockUser = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(mockUser);
            when(mockUser.getUsername()).thenReturn("john_doe");

            ReaderDetails readerDetails = mock(ReaderDetails.class);
            Photo mockPhoto = new Photo(Paths.get("photo.png"));
            when(readerDetails.getPhoto()).thenReturn(mockPhoto);
            when(readerDetails.getReaderNumber()).thenReturn("2024/1");
            when(readerDetails.getVersion()).thenReturn(1L);
            when(readerService.findByUsername("john_doe")).thenReturn(Optional.of(readerDetails));

            ResponseEntity<Void> response = readerController.deleteReaderPhoto(authentication);

            assertEquals(200, response.getStatusCodeValue());
            verify(fileStorageService).deleteFile("photo.png");
            verify(readerService).removeReaderPhoto("2024/1", 1L);
        }

        /** Ensures NotFoundException is thrown when trying to delete a photo that doesn't exist. */
        @Test
        void shouldThrowNotFoundWhenDeletingNonexistentPhoto() {
            User mockUser = mock(User.class);
            when(userService.getAuthenticatedUser(authentication)).thenReturn(mockUser);
            when(mockUser.getUsername()).thenReturn("john_doe");

            ReaderDetails readerDetails = mock(ReaderDetails.class);
            when(readerDetails.getPhoto()).thenReturn(null);
            when(readerService.findByUsername("john_doe")).thenReturn(Optional.of(readerDetails));

            assertThrows(NotFoundException.class, () -> readerController.deleteReaderPhoto(authentication));
        }
    }
}