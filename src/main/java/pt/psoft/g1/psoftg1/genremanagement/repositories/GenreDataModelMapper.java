package pt.psoft.g1.psoftg1.genremanagement.repositories;

import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

public interface GenreDataModelMapper {
    GenreDataModel toDataModel(Genre genre);
    Genre toDomain(GenreDataModel dataModel);
}