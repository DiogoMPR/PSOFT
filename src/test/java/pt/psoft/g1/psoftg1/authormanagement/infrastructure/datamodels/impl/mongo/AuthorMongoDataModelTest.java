package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;

import static org.junit.jupiter.api.Assertions.*;

class AuthorMongoDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            NameDataModel name = new NameDataModel("John Doe");
            BioMongoDataModel bio = new BioMongoDataModel("Author biography");
            String authorNumber = "A001";
            long version = 2L;
            String photoURI = "http://photo.com/author.jpg";

            AuthorMongoDataModel author = new AuthorMongoDataModel(authorNumber, version, name, bio, photoURI);

            assertEquals(authorNumber, author.getAuthorNumber());
            assertEquals(version, author.getVersion());
            assertEquals("John Doe", author.getName());
            assertEquals("Author biography", author.getBio());
            assertEquals(photoURI, author.getPhotoURI());
        }

        @Test
        void testSettersAndGetters() {
            AuthorMongoDataModel author = new AuthorMongoDataModel();

            NameDataModel newName = new NameDataModel("Alice Smith");
            BioMongoDataModel newBio = new BioMongoDataModel("New biography text");
            String newAuthorNumber = "B002";
            long newVersion = 5L;
            String newPhotoURI = "http://example.com/photo.png";

            author.setAuthorNumber(newAuthorNumber);
            author.setVersion(newVersion);
            author.setName(newName);
            author.setBio(newBio);
            author.setPhotoURI(newPhotoURI);

            assertEquals(newAuthorNumber, author.getAuthorNumber());
            assertEquals(newVersion, author.getVersion());
            assertEquals("Alice Smith", author.getName());
            assertEquals("New biography text", author.getBio());
            assertEquals(newPhotoURI, author.getPhotoURI());
        }

        @Test
        void testDefaultConstructor() {
            AuthorMongoDataModel author = new AuthorMongoDataModel();

            assertNull(author.getAuthorNumber());
            assertEquals(0L, author.getVersion());
            assertNull(author.getName());
            assertNull(author.getBio());
            assertNull(author.getPhotoURI());
        }

        @Test
        void testHandlesNullValues() {
            AuthorMongoDataModel author = new AuthorMongoDataModel(null, 0L, null, null, null);

            assertNull(author.getAuthorNumber());
            assertEquals(0L, author.getVersion());
            assertNull(author.getName());
            assertNull(author.getBio());
            assertNull(author.getPhotoURI());
        }

        @Test
        void testSettersAcceptNull() {
            NameDataModel name = new NameDataModel("John Doe");
            BioMongoDataModel bio = new BioMongoDataModel("Some bio");
            AuthorMongoDataModel author = new AuthorMongoDataModel("123", 1L, name, bio, "uri");

            author.setName(null);
            author.setBio(null);
            author.setPhotoURI(null);

            assertNull(author.getName());
            assertNull(author.getBio());
            assertNull(author.getPhotoURI());
        }
    }
}