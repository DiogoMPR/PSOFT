package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.mapstruct.Mapper;
import pt.psoft.g1.psoftg1.shared.model.Name;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameDataModel;

@Mapper(componentModel = "spring")
public interface NameEntityMapper {

    Name toModel(NameDataModel entity);

    NameDataModel toEntity(Name model);

    default String map(NameDataModel value)
    {
        return value == null ? null : value.getName();
    }

    default String map(Name value)
    {
        return value == null ? null : value.getName();
    }

    default Name map(String value)
    {
        return value == null ? null : new Name(value);
    }
}
