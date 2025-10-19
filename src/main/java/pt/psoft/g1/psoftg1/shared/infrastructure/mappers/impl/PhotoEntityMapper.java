package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.mapstruct.Mapper;

import pt.psoft.g1.psoftg1.shared.model.Photo;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.PhotoDataModel;

import java.nio.file.Paths;

@Mapper(componentModel = "spring")
public interface PhotoEntityMapper
{
    default Photo toModel(PhotoDataModel entity)
    {
        return entity == null ? null : new Photo(Paths.get(entity.getPhotoFile()));
    }

    default PhotoDataModel toEntity(Photo model)
    {
        return model == null ? null : new PhotoDataModel(model.getPhotoFile().toString());
    }

    default String map(PhotoDataModel value)
    {
        return value == null ? null : value.getPhotoFile();
    }
}
