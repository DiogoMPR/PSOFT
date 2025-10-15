package pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModelMapper;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})  // Disponível para profiles com Redis
public class AuthorRedisMapper implements AuthorDataModelMapper {
    
    @Override
    public AuthorDataModel toDataModel(Author author) {
        if (author == null) return null;
        
        return new AuthorRedisDataModel(
            author.getAuthorNumber(),
            author.getName() != null ? author.getName() : null,
            author.getBio() != null ? author.getBio() : null,
            author.getPhoto() != null ? author.getPhoto().toString() : null,
            author.getVersion()
        );
    }

    @Override
    public Author toDomain(AuthorDataModel dataModel) {
        if (dataModel == null) return null;
        
        AuthorRedisDataModel redisData = (AuthorRedisDataModel) dataModel;
        
        // Cria Author usando o construtor
        Author author = new Author(
            redisData.getName(),
            redisData.getBio(),
            redisData.getPhotoURI()
        );
        
        // Define campos internos via reflection ou métodos se existirem
        try {
            java.lang.reflect.Field authorNumberField = Author.class.getDeclaredField("authorNumber");
            authorNumberField.setAccessible(true);
            authorNumberField.set(author, redisData.getAuthorNumber());
            
            java.lang.reflect.Field versionField = Author.class.getDeclaredField("version");
            versionField.setAccessible(true);
            versionField.set(author, redisData.getVersion());
        } catch (Exception e) {
            // Log error
        }
        
        return author;
    }
}