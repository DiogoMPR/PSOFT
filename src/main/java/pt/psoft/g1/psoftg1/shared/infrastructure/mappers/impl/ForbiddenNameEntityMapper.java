package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.mapstruct.Mapper;

import pt.psoft.g1.psoftg1.shared.model.ForbiddenName;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.ForbiddenNameDataModel;

@Mapper(componentModel = "spring")
public interface ForbiddenNameEntityMapper
{
    ForbiddenName toModel(ForbiddenNameDataModel entity);
    ForbiddenNameDataModel toEntity(ForbiddenName model);
}