package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameRedisDataModel;

import static org.junit.jupiter.api.Assertions.*;

class AuthorRedisDataModelTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void testConstructorAndGetters() {
            String authorNumber = "A001";
            String name = "John Doe";
            String bio = "Author biography";
            String photoURI = "http://photo.com/author.jpg";
            long version = 2L;

            AuthorRedisDataModel author = new AuthorRedisDataModel(authorNumber, name, bio, photoURI, version);

            assertEquals(authorNumber, author.getAuthorNumber());
            assertEquals(version, author.getVersion());
            assertEquals(name, author.getName());
            assertEquals(bio, author.getBio());
            assertEquals(photoURI, author.getPhotoURI());
        }

        @Test
        void testSettersAndGetters() {
            AuthorRedisDataModel author = new AuthorRedisDataModel();

            NameRedisDataModel newName = new NameRedisDataModel("Alice Smith");
            BioRedisDataModel newBio = new BioRedisDataModel("New biography text");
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
            AuthorRedisDataModel author = new AuthorRedisDataModel();

            assertNull(author.getAuthorNumber());
            assertNull(author.getVersion());
            assertNull(author.getName());
            assertNull(author.getBio());
            assertNull(author.getPhotoURI());
        }

        @Test
        void testHandlesNullValues() {
            AuthorRedisDataModel author = new AuthorRedisDataModel(null, null, null, null, null);

            assertNull(author.getAuthorNumber());
            assertEquals(0L, author.getVersion());
            assertNull(author.getName());
            assertNull(author.getBio());
            assertNull(author.getPhotoURI());
        }

        @Test
        void testSettersAcceptNull() {
            AuthorRedisDataModel author = new AuthorRedisDataModel("123", "John Doe", "Some bio", "uri", 1L);

            author.setName(null);
            author.setBio(null);
            author.setPhotoURI(null);

            assertNull(author.getName());
            assertNull(author.getBio());
            assertNull(author.getPhotoURI());
        }

        @Test
        void testGetNameValueAndBioValue() {
            AuthorRedisDataModel author = new AuthorRedisDataModel("123", "John Doe", "Bio text", "uri", 1L);

            assertEquals("John Doe", author.getNameValue());
            assertEquals("Bio text", author.getBioValue());

            // When null
            AuthorRedisDataModel nullAuthor = new AuthorRedisDataModel("456", null, null, null, 1L);
            assertNull(nullAuthor.getNameValue());
            assertNull(nullAuthor.getBioValue());
        }
    }
}