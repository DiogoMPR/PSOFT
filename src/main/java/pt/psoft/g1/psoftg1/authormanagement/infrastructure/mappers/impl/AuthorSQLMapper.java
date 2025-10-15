package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModelMapper;


@Component
@Profile({"jpa", "jpa_redis"})  // Disponível para ambos os profiles
public class AuthorSQLMapper implements AuthorDataModelMapper {
    
    @Override
    public AuthorDataModel toDataModel(Author author) {
        if (author == null) return null;
        
        return new AuthorSQLDataModel(
            author.getAuthorNumber(),
            author.getName(),
            author.getBio(),
            author.getPhotoURI(),
            author.getVersion() != null ? author.getVersion() : 0L
        );
    }

    @Override
    public Author toDomain(AuthorDataModel dataModel) {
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
