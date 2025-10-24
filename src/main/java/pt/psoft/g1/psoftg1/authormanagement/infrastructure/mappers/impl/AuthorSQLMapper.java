package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

@Component
@Profile({"jpa", "jpa_redis"})
public class AuthorSQLMapper {

    public AuthorSQLDataModel toDataModel(Author author) {
        if (author == null) return null;
        return new AuthorSQLDataModel(
            author.getAuthorNumber(),
            author.getName(),
            author.getBio(),
            author.getPhotoURI(), 
            author.getVersion()
        );
    }

    public Author toDomain(AuthorSQLDataModel dataModel) {
        if (dataModel == null) return null;
        Author author = new Author(
            dataModel.getName(),
            dataModel.getBio(), 
            dataModel.getPhotoURI() 
        );
        author.setAuthorNumber(dataModel.getAuthorNumber());
        author.setVersion(dataModel.getVersion());
        return author;
    }
}
