package pt.psoft.g1.psoftg1.readermanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.readermanagement.services.UpdateReaderRequest;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;

import java.lang.reflect.Field;
import java.util.List;

import static junit.framework.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ReaderDetails}.
 *
 * Tests are written in isolation using Mockito to mock dependencies.
 * Opaque-box tests focus on expected behavior, while transparent-box
 * tests verify internal logic consistency and version control.
 */
public class ReaderDetailsTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        /**
         * Verifies that creating a ReaderDetails with a null Reader or phone number
         * throws an IllegalArgumentException due to invalid arguments.
         */
        @Test
        void shouldThrowWhenReaderOrPhoneNumberIsNull() {
            Reader mockReader = mock(Reader.class);

            assertThrows(IllegalArgumentException.class,
                    () -> new ReaderDetails(1, null, "2000-01-01", "912345678", true, true, true, null, null));

            assertThrows(IllegalArgumentException.class,
                    () -> new ReaderDetails(1, mockReader, "2000-01-01", null, true, true, true, null, null));
        }

        /**
         * Verifies that ReaderDetails can be created successfully
         * when all provided arguments are valid.
         */
        @Test
        void shouldCreateReaderDetailsSuccessfullyWithValidArguments() {
            Reader mockReader = mock(Reader.class);

            ReaderDetails readerDetails = new ReaderDetails(
                    1, mockReader, "2000-01-01", "912345678",
                    true, true, false, "photo.png", List.of(mock(Genre.class))
            );

            assertNotNull(readerDetails);
            assertEquals("912345678", readerDetails.getPhoneNumber());
            assertTrue(readerDetails.isGdprConsent());
            assertTrue(readerDetails.isMarketingConsent());
            assertFalse(readerDetails.isThirdPartySharingConsent());
        }

        /**
         * Ensures that if GDPR consent is set to false, an exception is thrown
         * since the client specifications require it to be always true.
         */
        @Test
        void shouldRejectIfGdprConsentIsFalse() {
            Reader mockReader = mock(Reader.class);

            assertThrows(IllegalArgumentException.class,
                    () -> new ReaderDetails(1, mockReader, "2000-01-01", "912345678", false, true, true, null, null));
        }

        /**
         * Ensures that getReaderNumber() returns the correct formatted reader number.
         */
        @Test
        void shouldReturnFormattedReaderNumber() {
            Reader mockReader = mock(Reader.class);
            ReaderDetails readerDetails = new ReaderDetails(
                    25, mockReader, "2000-01-01", "912345678",
                    true, true, true, null, null
            );

            assertTrue(readerDetails.getReaderNumber().contains("/"));
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Verifies that applying a patch with a mismatched version throws a ConflictException.
         */
        @Test
        void shouldThrowConflictExceptionWhenVersionMismatch() throws Exception {
            Reader mockReader = mock(Reader.class);
            ReaderDetails readerDetails = new ReaderDetails(
                    1, mockReader, "2000-01-01", "912345678",
                    true, true, true, null, null
            );

            // set version manually via reflection
            Field versionField = ReaderDetails.class.getDeclaredField("version");
            versionField.setAccessible(true);
            versionField.set(readerDetails, 1L);

            UpdateReaderRequest mockRequest = mock(UpdateReaderRequest.class);

            assertThrows(ConflictException.class,
                    () -> readerDetails.applyPatch(10, mockRequest, null, null));
        }

        /**
         * Verifies that removePhoto() throws a ConflictException when versions do not match.
         */
        @Test
        void shouldThrowConflictExceptionWhenRemovingPhotoWithWrongVersion() throws Exception {
            Reader mockReader = mock(Reader.class);
            ReaderDetails readerDetails = new ReaderDetails(
                    1, mockReader, "2000-01-01", "912345678",
                    true, true, true, "photo.png", null
            );

            Field versionField = ReaderDetails.class.getDeclaredField("version");
            versionField.setAccessible(true);
            versionField.set(readerDetails, 1L);

            assertThrows(ConflictException.class,
                    () -> readerDetails.removePhoto(99L));
        }

        /**
         * Ensures that applyPatch updates the internal fields correctly
         * when the version matches and all inputs are valid.
         */
        @Test
        void shouldApplyPatchAndUpdateFieldsCorrectly() throws Exception {
            Reader mockReader = mock(Reader.class);
            UpdateReaderRequest mockRequest = mock(UpdateReaderRequest.class);

            when(mockRequest.getBirthDate()).thenReturn("1999-12-31");
            when(mockRequest.getPhoneNumber()).thenReturn("923456789");
            when(mockRequest.getMarketing()).thenReturn(true);
            when(mockRequest.getThirdParty()).thenReturn(false);
            when(mockRequest.getFullName()).thenReturn("John Doe");
            when(mockRequest.getUsername()).thenReturn("john_doe");
            when(mockRequest.getPassword()).thenReturn("securePass");

            ReaderDetails readerDetails = new ReaderDetails(
                    1, mockReader, "2000-01-01", "912345678",
                    true, false, true, "photo.png", null
            );

            Field versionField = ReaderDetails.class.getDeclaredField("version");
            versionField.setAccessible(true);
            versionField.set(readerDetails, 1L);

            readerDetails.applyPatch(1L, mockRequest, "new_photo.png", List.of(mock(Genre.class)));

            verify(mockReader).setName("John Doe");
            verify(mockReader).setUsername("john_doe");
            verify(mockReader).setPassword("securePass");
        }
    }
}
