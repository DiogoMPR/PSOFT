package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.mapstruct.Mapper;
import org.springframework.context.annotation.Profile;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.PhotoDataModel;
import pt.psoft.g1.psoftg1.shared.model.Photo;

import java.nio.file.Paths;

/**
 * Mapper interface for converting between {@link PhotoDataModel}
 * and the domain model {@link Photo}.
 * <p>
 * This mapper isolates the domain layer from MongoDB-specific data models,
 * enabling flexible data persistence strategies.
 * </p>
 */
@Profile("mongo")
@Mapper(componentModel = "spring")
public interface PhotoEntityMongoMapper {

    /**
     * Converts a MongoDB data model to the domain model {@link Photo}.
     *
     * @param entity the MongoDB photo entity
     * @return the corresponding domain {@link Photo}, or {@code null} if input is null
     */
    default Photo toModel(PhotoDataModel entity) {
        return entity == null ? null : new Photo(Paths.get(entity.getPhotoFile()));
    }

    /**
     * Converts a domain {@link Photo} to a MongoDB data model.
     *
     * @param model the domain model
     * @return the corresponding MongoDB entity, or {@code null} if input is null
     */
    default PhotoDataModel toEntity(Photo model) {
        return model == null ? null : new PhotoDataModel(model.getPhotoFile().toString());
    }

    /**
     * Maps a MongoDB photo entity to its file path string.
     *
     * @param value the photo data model
     * @return the photo file path, or {@code null} if input is null
     */
    default String map(PhotoDataModel value) {
        return value == null ? null : value.getPhotoFile();
    }
}
