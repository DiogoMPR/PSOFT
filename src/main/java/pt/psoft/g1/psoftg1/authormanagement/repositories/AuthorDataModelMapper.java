package pt.psoft.g1.psoftg1.authormanagement.repositories;

import pt.psoft.g1.psoftg1.authormanagement.model.Author;

public interface AuthorDataModelMapper {
    AuthorDataModel toDataModel(Author author);
    Author toDomain(AuthorDataModel dataModel);
}