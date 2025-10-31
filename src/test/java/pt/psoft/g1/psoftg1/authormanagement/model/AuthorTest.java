package pt.psoft.g1.psoftg1.authormanagement.model;

import org.hibernate.StaleObjectStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.services.CreateAuthorRequest;
import pt.psoft.g1.psoftg1.authormanagement.services.UpdateAuthorRequest;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.shared.model.EntityWithPhoto;
import pt.psoft.g1.psoftg1.shared.model.Photo;


import static org.junit.jupiter.api.Assertions.*;

class AuthorTest {

    private Author author;

    @BeforeEach
    void setUp() {
        author = new Author("Kent Beck", "TDD Pioneer", "photo1.png");
        author.setAuthorNumber("A1");
        author.setVersion(1L);
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void constructor_shouldInitializeFieldsCorrectly() {
            Author author = new Author("Robert Martin", "Author of Clean Code", "photo.png");

            assertEquals("Robert Martin", author.getName());
            assertEquals("Author of Clean Code", author.getBio());
            assertEquals("photo.png", author.getPhotoURI());
        }

        @Test
        void setNameAndBio_shouldUpdateValues() {
            Author author = new Author("Old Name", "Old Bio", "pic.png");

            author.setName("New Name");
            author.setBio("New Bio");

            assertEquals("New Name", author.getName());
            assertEquals("New Bio", author.getBio());
        }

        @Test
        void applyPatch_shouldUpdateFieldsWhenVersionsMatch() {
            Author author = new Author("Old Name", "Old Bio", "old.png");
            author.setVersion(1L);

            UpdateAuthorRequest request = new UpdateAuthorRequest();
            request.setName("New Name");
            request.setBio("New Bio");
            request.setPhotoURI("new.png");

            author.applyPatch(1L, request);

            assertEquals("New Name", author.getName());
            assertEquals("New Bio", author.getBio());
            assertEquals("new.png", author.getPhotoURI());
        }

        @Test
        void applyPatch_shouldThrowWhenVersionsDoNotMatch() {
            Author author = new Author("Old Name", "Old Bio", "photo.png");
            author.setVersion(2L);

            UpdateAuthorRequest request = new UpdateAuthorRequest();
            request.setName("New Name");

            assertThrows(
                    StaleObjectStateException.class,
                    () -> author.applyPatch(1L, request),
                    "Should throw when version does not match"
            );
        }

        @Test
        void removePhoto_shouldRemovePhotoWhenVersionsMatch() {
            Author author = new Author("Robert Martin", "Author", "photo.png");
            author.setVersion(3L);

            author.removePhoto(3L);

            assertNull(author.getPhotoURI());
        }

        @Test
        void removePhoto_shouldThrowConflictExceptionWhenVersionsDoNotMatch() {
            Author author = new Author("Robert Martin", "Author", "photo.png");
            author.setVersion(3L);

            assertThrows(
                    ConflictException.class,
                    () -> author.removePhoto(2L),
                    "Should throw when version does not match"
            );
        }

        @Test
        void getPhotoURI_shouldReturnNullWhenNoPhoto() {
            Author author = new Author("Test", "Bio", null);

            assertNull(author.getPhotoURI());
        }

        @Test
        void setAuthorNumberAndVersion_shouldPersistValues() {
            Author author = new Author("Name", "Bio", "photo.png");

            author.setAuthorNumber("A1");
            author.setVersion(10L);

            assertEquals("A1", author.getId());
            assertEquals(10L, author.getVersion());
        }

        // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
        @Nested
        class TransparentBoxTests {

            @Test
            void applyPatch_shouldUpdateFieldsWhenVersionsMatch() {
                UpdateAuthorRequest req = new UpdateAuthorRequest("Updated Bio", "Updated Name", null, "updatedPhoto.png");

                author.applyPatch(1L, req);

                assertEquals("Updated Name", author.getName());
                assertEquals("Updated Bio", author.getBio());
                assertEquals("updatedPhoto.png", author.getPhotoURI());
            }

            @Test
            void applyPatch_shouldThrowExceptionWhenVersionMismatch() {
                UpdateAuthorRequest req = new UpdateAuthorRequest("New Bio", "New Name", null, "new.png");

                assertThrows(StaleObjectStateException.class, () -> author.applyPatch(2L, req));
            }

            @Test
            void applyPatch_shouldOnlyUpdateProvidedFields() {
                UpdateAuthorRequest req = new UpdateAuthorRequest(null, "Only Name Updated", null, null);

                author.applyPatch(1L, req);

                assertEquals("Only Name Updated", author.getName());
                assertEquals("TDD Pioneer", author.getBio()); // unchanged
                assertEquals("photo1.png", author.getPhotoURI()); // unchanged
            }

            @Test
            void removePhoto_shouldSetPhotoToNullWhenVersionMatches() {
                author.removePhoto(1L);

                assertNull(author.getPhotoURI());
            }

            @Test
            void removePhoto_shouldThrowConflictExceptionWhenVersionMismatch() {
                assertThrows(ConflictException.class, () -> author.removePhoto(2L));
            }

            @Test
            void setName_shouldUpdateInternalNameField() {
                author.setName("Martin Fowler");

                assertEquals("Martin Fowler", author.getName());
            }

            @Test
            void setBio_shouldUpdateInternalBioField() {
                author.setBio("Refactoring expert");

                assertEquals("Refactoring expert", author.getBio());
            }

            @Test
            void setVersion_shouldChangeVersionCorrectly() {
                author.setVersion(5L);
                assertEquals(5L, author.getVersion());
            }

            @Test
            void setAuthorNumber_shouldChangeIdCorrectly() {
                author.setAuthorNumber("A9");
                assertEquals("A9", author.getId());
            }
        }
    }
}