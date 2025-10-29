package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo.AuthorMongoDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.mongo.BioMongoDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.model.Bio;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;
import pt.psoft.g1.psoftg1.shared.model.Name;

/**
 * Implementation of AuthorDataModelMapper responsible for converting
 * between {@link AuthorMongoDataModel} (MongoDB representation)
 * and {@link Author} (domain model representation).
 * <p>
 * This class acts as a bidirectional mapper, ensuring that data can be seamlessly
 * transferred between the persistence and domain layers without exposing
 * persistence details to the domain model.
 * </p>
 *
 * <p>Spring automatically detects and injects this component where needed.</p>
 */
@Component
@Profile("mongodb")
public class AuthorMongoMapper {

    /**
     * Converts a {@link AuthorMongoDataModel} instance into a {@link Author} domain object.
     *
     * @param d the {@code AuthorMongoDataModel} to convert
     * @return a corresponding {@code Author} domain object, or {@code null} if input is null
     */
    public Author toDomain(AuthorMongoDataModel d) {
        if (d == null) return null;

        Name name = d.getName() != null ? new Name(d.getName()) : null;

        Bio bio = d.getBio() != null ? new Bio(d.getBio()) : null;

        Author a = new Author(name.getName(), bio.toString(), d.getPhotoURI());

        if (d.getAuthorNumber() != null) {
            try {
                a.setAuthorNumber(d.getAuthorNumber());
            } catch (NumberFormatException ignored) {}
        }

        a.setVersion(d.getVersion());
        return a;
    }

    /**
     * Converts a {@link Author} domain object into a {@link AuthorMongoDataModel}.
     *
     * @param domain the {@code Author} domain object to convert
     * @return a corresponding {@code AuthorMongoDataModel}, or {@code null} if input is null
     */
    public AuthorMongoDataModel toDataModel(Author domain) {
        if (domain == null) return null;

        NameDataModel nameDataModel = null;
        if (domain.getName() != null) {
            nameDataModel = new NameDataModel(domain.getName());
        }

        BioMongoDataModel bioMongo = null;
        if (domain.getBio() != null) {
            bioMongo = new BioMongoDataModel(domain.getBio());
        }

        return new AuthorMongoDataModel(
                domain.getAuthorNumber() != null ? domain.getAuthorNumber().toString() : null,
                domain.getVersion(),
                nameDataModel,
                bioMongo,
                domain.getPhotoURI()
        );
    }
}
