package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo.AuthorMongoDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo.BioMongoDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.model.Bio;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;
import pt.psoft.g1.psoftg1.shared.model.Name;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class AuthorMongoMapperTest {

    private AuthorMongoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new AuthorMongoMapper();
    }

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void shouldReturnNullWhenInputIsNull() {
            assertNull(mapper.toDomain(null));
        }

        @Test
        void shouldMapValidMongoToDomain() {
            NameDataModel name = new NameDataModel("John Doe");
            BioMongoDataModel bio = new BioMongoDataModel("Experienced writer");
            AuthorMongoDataModel mongoModel = new AuthorMongoDataModel("FGHJFCEJ", 1L, name, bio, "photo.png");

            Author domain = mapper.toDomain(mongoModel);

            assertNotNull(domain);
            assertEquals("John Doe", domain.getName().toString());
            assertEquals("Experienced writer", domain.getBio().toString());
            assertEquals("photo.png", domain.getPhotoURI());
            assertEquals("FGHJFCEJ", domain.getAuthorNumber());
            assertEquals(1L, domain.getVersion());
        }

        @Test
        void shouldIgnoreInvalidAuthorNumberFormat() {
            NameDataModel name = new NameDataModel("Jane Doe");
            BioMongoDataModel bio = new BioMongoDataModel("Author bio text");
            AuthorMongoDataModel mongoModel = new AuthorMongoDataModel("invalid", 1L, name, bio, "photo.png");

            Author domain = mapper.toDomain(mongoModel);

            assertNotNull(domain);
        }


        @Test
        void shouldMapValidDomainToMongo() {
            Name name = new Name("John Doe");
            Bio bio = new Bio("Experienced writer");
            Author domain = new Author(name.toString(), bio.toString(), "photo.png");
            domain.setAuthorNumber("FGHJKFSDF");
            domain.setVersion(3L);

            AuthorMongoDataModel mongoModel = mapper.toDataModel(domain);

            assertNotNull(mongoModel);
            assertEquals("FGHJKFSDF", mongoModel.getAuthorNumber());
            assertEquals(3L, mongoModel.getVersion());
            assertEquals("John Doe", mongoModel.getName());
            assertEquals("Experienced writer", mongoModel.getBio());
            assertEquals("photo.png", mongoModel.getPhotoURI());
        }

        @Test
        void shouldHandleNullNestedFieldsGracefully() {
            Author domain = Mockito.mock(Author.class);
            when(domain.getName()).thenReturn(null);
            when(domain.getBio()).thenReturn(null);
            when(domain.getPhotoURI()).thenReturn(null);

            AuthorMongoDataModel mongoModel = mapper.toDataModel(domain);

            assertNotNull(mongoModel);
            assertNull(mongoModel.getName());
            assertNull(mongoModel.getBio());
            assertNull(mongoModel.getPhotoURI());
        }
    }
}