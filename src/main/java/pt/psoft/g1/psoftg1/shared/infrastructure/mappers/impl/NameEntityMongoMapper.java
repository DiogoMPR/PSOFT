package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.mapstruct.Mapper;
import org.springframework.context.annotation.Profile;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;
import pt.psoft.g1.psoftg1.shared.model.Name;

/**
 * Mapper interface for converting between {@link NameDataModel}
 * and the domain model {@link Name}.
 * <p>
 * This interface allows conversion between MongoDB persistence entities
 * and the domain model without coupling the business logic to the data layer.
 * </p>
 */
@Profile("mongo")
@Mapper(componentModel = "spring")
public interface NameEntityMongoMapper {

    /**
     * Converts a MongoDB data model to a domain {@link Name}.
     *
     * @param entity the MongoDB entity
     * @return the corresponding domain model
     */
    Name toModel(NameDataModel entity);

    /**
     * Converts a domain {@link Name} to a MongoDB data model.
     *
     * @param model the domain model
     * @return the corresponding MongoDB entity
     */
    NameDataModel toEntity(Name model);

    /**
     * Maps a {@link NameDataModel} to its string value.
     *
     * @param value the data model to extract the name from
     * @return the name string, or null if the value is null
     */
    default String map(NameDataModel value) {
        return value == null ? null : value.getName();
    }

    /**
     * Maps a {@link Name} domain model to its string value.
     *
     * @param value the domain model to extract the name from
     * @return the name string, or null if the value is null
     */
    default String map(Name value) {
        return value == null ? null : value.getName();
    }

    /**
     * Converts a string to a domain {@link Name}.
     *
     * @param value the string to convert
     * @return a new {@link Name} instance, or null if the value is null
     */
    default Name map(String value) {
        return value == null ? null : new Name(value);
    }
}
