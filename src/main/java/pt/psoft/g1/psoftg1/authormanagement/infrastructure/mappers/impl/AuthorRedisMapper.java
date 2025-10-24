package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class AuthorRedisMapper {

    public AuthorRedisDataModel toDataModel(Author author) {
        if (author == null) return null;
        return new AuthorRedisDataModel(
            author.getAuthorNumber(),
            author.getName(),
            author.getBio(),
            author.getPhotoURI(),
            author.getVersion()
        );
    }

    public Author toDomain(AuthorRedisDataModel dataModel) {
        if (dataModel == null) return null;
        Author author = new Author(
            dataModel.getNameValue(),
            dataModel.getBioValue(),
            dataModel.getPhotoURI()
        );
        author.setAuthorNumber(dataModel.getAuthorNumber());
        author.setVersion(dataModel.getVersion());
        return author;
    }
}