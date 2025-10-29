package pt.psoft.g1.psoftg1.authormanagement.model;

import org.hibernate.StaleObjectStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.authormanagement.services.CreateAuthorRequest;
import pt.psoft.g1.psoftg1.authormanagement.services.UpdateAuthorRequest;
import pt.psoft.g1.psoftg1.shared.model.EntityWithPhoto;
import pt.psoft.g1.psoftg1.shared.model.Photo;


import static org.junit.jupiter.api.Assertions.*;

class AuthorTest {
    private final String validName = "João Alberto";
    private final String validBio = "O João Alberto nasceu em Chaves e foi pedreiro a maior parte da sua vida.";

    private final UpdateAuthorRequest request = new UpdateAuthorRequest(validName, validBio, null, null);

    private static class EntityWithPhotoImpl extends EntityWithPhoto { }
    @BeforeEach
    void setUp() {
    }
    /*
    @Test
    void ensureNameNotNull(){
        assertThrows(IllegalArgumentException.class, () -> new Author(null,validBio, null));
    }

    @Test
    void ensureBioNotNull(){
        assertThrows(IllegalArgumentException.class, () -> new Author(validName,null, null));
    }

    @Test
    void whenVersionIsStaleItIsNotPossibleToPatch() {
        final var subject = new Author(validName,validBio, null);

        assertThrows(StaleObjectStateException.class, () -> subject.applyPatch(999, request));
    }

    @Test
    void testCreateAuthorWithoutPhoto() {
        Author author = new Author(validName, validBio, null);
        assertNotNull(author);
        assertNull(author.getPhoto());
    }

    @Test
    void testCreateAuthorRequestWithPhoto() {
        CreateAuthorRequest request = new CreateAuthorRequest(validName, validBio, null, "photoTest.jpg");
        Author author = new Author(request.getName(), request.getBio(), "photoTest.jpg");
        assertNotNull(author);
        assertEquals(request.getPhotoURI(), author.getPhoto().getPhotoFile());
    }

    @Test
    void testCreateAuthorRequestWithoutPhoto() {
        CreateAuthorRequest request = new CreateAuthorRequest(validName, validBio, null, null);
        Author author = new Author(request.getName(), request.getBio(), null);
        assertNotNull(author);
        assertNull(author.getPhoto());
    }

    @Test
    void testEntityWithPhotoSetPhotoInternalWithValidURI() {
        EntityWithPhoto entity = new EntityWithPhotoImpl();
        String validPhotoURI = "photoTest.jpg";
        entity.setPhoto(validPhotoURI);
        assertNotNull(entity.getPhoto());
    }

    @Test
    void ensurePhotoCanBeNull_AkaOptional() {
        Author author = new Author(validName, validBio, null);
        assertNull(author.getPhoto());
    }

    @Test
    void ensureValidPhoto() {
        Author author = new Author(validName, validBio, "photoTest.jpg");
        Photo photo = author.getPhoto();
        assertNotNull(photo);
        assertEquals("photoTest.jpg", photo.getPhotoFile());
    }

    @Test
    void ensureNameCannotBeEmpty() {
        // Transparent-box: valida regra de negócio
        assertThrows(IllegalArgumentException.class, () -> new Author("", validBio, null));
    }

    @Test
    void ensureNameCannotBeBlank() {
        // Transparent-box: valida regra de negócio
        assertThrows(IllegalArgumentException.class, () -> new Author("   ", validBio, null));
    }

    @Test
    void ensureApplyPatchUpdatesNameWhenProvided() {
        // Transparent-box: testa lógica interna de patch
        Author author = new Author(validName, validBio, null);
        author.setVersion(1L);

        UpdateAuthorRequest request = new UpdateAuthorRequest();
        request.setName("New Name");

        author.applyPatch(1L, request);

        assertEquals("New Name", author.getName());
        assertEquals(validBio, author.getBio()); // Bio não muda
    }

    @Test
    void ensureApplyPatchUpdatesBioWhenProvided() {
        // Transparent-box: testa lógica interna de patch
        Author author = new Author(validName, validBio, null);
        author.setVersion(1L);

        UpdateAuthorRequest request = new UpdateAuthorRequest();
        request.setBio("New bio");

        author.applyPatch(1L, request);

        assertEquals(validName, author.getName()); // Nome não muda
        assertEquals("New bio", author.getBio());
    }

    @Test
    void ensureApplyPatchUpdatesPhotoWhenProvided() {
        // Transparent-box: testa lógica interna de patch de foto
        Author author = new Author(validName, validBio, "old.jpg");
        author.setVersion(1L);

        UpdateAuthorRequest request = new UpdateAuthorRequest();
        request.setPhotoURI("new.jpg");

        author.applyPatch(1L, request);

        assertEquals("new.jpg", author.getPhotoURI());
    }

    @Test
    void ensureApplyPatchDoesNotChangeFieldsWhenNull() {
        // Transparent-box: testa patch parcial
        Author author = new Author(validName, validBio, "photo.jpg");
        author.setVersion(1L);

        UpdateAuthorRequest request = new UpdateAuthorRequest();
        request.setName(null); // Não muda
        request.setBio(null);  // Não muda
        request.setPhotoURI(null); // Não muda

        author.applyPatch(1L, request);

        assertEquals(validName, author.getName());
        assertEquals(validBio, author.getBio());
        assertEquals("photo.jpg", author.getPhotoURI());
    }

    @Test
    void ensureMultipleSequentialPatches() {
        // Transparent-box: testa estado após múltiplas mudanças
        Author author = new Author(validName, validBio, null);
        author.setVersion(1L);

        UpdateAuthorRequest request1 = new UpdateAuthorRequest();
        request1.setName("First Update");
        author.applyPatch(1L, request1);

        author.setVersion(2L);
        UpdateAuthorRequest request2 = new UpdateAuthorRequest();
        request2.setBio("Second Update Bio");
        author.applyPatch(2L, request2);

        assertEquals("First Update", author.getName());
        assertEquals("Second Update Bio", author.getBio());
    }

    @Test
    void ensureRemovePhotoWithValidVersion() {
        // Transparent-box: testa remoção de foto
        Author author = new Author(validName, validBio, "photo.jpg");
        author.setVersion(2L);

        author.removePhoto(2L);

        assertNull(author.getPhoto());
    }

    @Test
    void ensureRemovePhotoThrowsExceptionWithStaleVersion() {
        // Transparent-box: testa controle de versão na remoção
        Author author = new Author(validName, validBio, "photo.jpg");
        author.setVersion(5L);

        assertThrows(Exception.class, () -> author.removePhoto(3L));
    }

    @Test
    void ensureAuthorNumberPersistence() {
        // Transparent-box: testa estado interno
        Author author = new Author(validName, validBio, null);
        author.setAuthorNumber("FGHJKFSDF");

        assertEquals("FGHJKFSDF", author.getAuthorNumber());
        assertEquals("FGHJKFSDF", author.getId());
    }

    @Test
    void ensureVersionConsistency() {
        // Transparent-box: testa estado interno de versão
        Author author = new Author(validName, validBio, null);
        author.setVersion(10L);

        assertEquals(10L, author.getVersion());
    }

    @Test
    void ensureGetNameReturnsCorrectValue() {
        // Transparent-box: testa conversão interna Name -> String
        Author author = new Author(validName, validBio, null);
        assertEquals(validName, author.getName());
    }

    @Test
    void ensureGetBioReturnsCorrectValue() {
        // Transparent-box: testa conversão interna Bio -> String
        Author author = new Author(validName, validBio, null);
        assertEquals(validBio, author.getBio());
    }

    @Test
    void ensureSetNameUpdatesValue() {
        // Transparent-box: testa mutação do nome
        Author author = new Author(validName, validBio, null);
        author.setName("New Name");
        assertEquals("New Name", author.getName());
    }

    @Test
    void ensureSetBioUpdatesValue() {
        // Transparent-box: testa mutação da bio
        Author author = new Author(validName, validBio, null);
        author.setBio("New bio text");
        assertEquals("New bio text", author.getBio());
    }

    @Test
    void ensureApplyPatchWithVersionMismatchDoesNotModify() {
        // Transparent-box: testa que estado não muda em caso de erro
        Author author = new Author(validName, validBio, null);
        author.setVersion(3L);

        UpdateAuthorRequest request = new UpdateAuthorRequest();
        request.setName("Should not change");

        assertThrows(StaleObjectStateException.class,
            () -> author.applyPatch(2L, request));

        assertEquals(validName, author.getName()); // Nome não mudou
    }

    @Test
    void ensureGetPhotoURIReturnsNullWhenNoPhoto() {
        // Transparent-box: testa lógica interna de acesso à foto
        Author author = new Author(validName, validBio, null);
        assertNull(author.getPhotoURI());
    }

    @Test
    void ensureGetPhotoURIReturnsCorrectValueWhenPhotoExists() {
        // Transparent-box: testa lógica interna de acesso à foto
        Author author = new Author(validName, validBio, "test.jpg");
        assertEquals("test.jpg", author.getPhotoURI());
    }

     */
}

