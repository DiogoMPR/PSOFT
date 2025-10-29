package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.mapstruct.Mapper;
import org.springframework.context.annotation.Profile;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.ForbiddenNameDataModel;
import pt.psoft.g1.psoftg1.shared.model.ForbiddenName;

/**
 * Mapper interface for converting between {@link ForbiddenNameDataModel}
 * and the domain model {@link ForbiddenName}.
 * <p>
 * This MapStruct mapper allows translation between MongoDB persistence models
 * and the domain layer without exposing database details.
 * </p>
 */
@Profile("mongo")
@Mapper(componentModel = "spring")
public interface ForbiddenNameEntityMongoMapper {

    /**
     * Converts a MongoDB entity to a domain model.
     *
     * @param entity the MongoDB entity to convert
     * @return the corresponding domain model
     */
    ForbiddenName toModel(ForbiddenNameDataModel entity);

    /**
     * Converts a domain model to a MongoDB entity.
     *
     * @param model the domain model to convert
     * @return the corresponding MongoDB entity
     */
    ForbiddenNameDataModel toEntity(ForbiddenName model);
}
