package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

/**
 * Mapper responsible for converting between
 * {@link GenreMongoDataModel} (MongoDB representation)
 * and {@link Genre} (domain model representation).
 * <p>
 * This component provides a clean separation between the persistence
 * layer (MongoDB) and the domain layer, ensuring that MongoDB-specific
 * details never leak into the domain model.
 * </p>
 *
 * <p>Spring automatically detects and injects this mapper where needed.</p>
 */
@Profile("mongodb")
@Component
public class GenreMongoMapper {

    /**
     * Converts a MongoDB data model ({@link GenreMongoDataModel})
     * into a domain model object ({@link Genre}).
     * <p>
     * This method reconstructs the domain entity using the
     * MongoDB-stored values while maintaining all domain constraints.
     * </p>
     *
     * @param dataModel the {@link GenreMongoDataModel} to convert
     * @return a corresponding {@link Genre} domain object,
     *         or {@code null} if the input is {@code null}
     */
    public Genre toDomain(GenreMongoDataModel dataModel) {
        if (dataModel == null) return null;

        Genre genre = new Genre(dataModel.getGenre());
        try {
            if (dataModel.getPk() != null) {
                genre.setPk(dataModel.getPk());
            }
        } catch (NumberFormatException ignored) {}

        return genre;
    }

    /**
     * Converts a domain model object ({@link Genre})
     * into its corresponding MongoDB data model ({@link GenreMongoDataModel}).
     * <p>
     * This transformation is used when persisting a genre entity
     * into the MongoDB collection.
     * </p>
     *
     * @param domain the {@link Genre} domain object to convert
     * @return a corresponding {@link GenreMongoDataModel},
     *         or {@code null} if the input is {@code null}
     */
    public GenreMongoDataModel toDataModel(Genre domain) {
        if (domain == null) return null;

        GenreMongoDataModel dataModel = new GenreMongoDataModel(domain.getGenre());
        if (domain.getPk() != null) {
            dataModel.setPk(domain.getPk().toString());
        }

        return dataModel;
    }
}
