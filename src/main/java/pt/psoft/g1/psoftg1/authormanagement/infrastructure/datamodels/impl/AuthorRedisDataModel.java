package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;


@RedisHash(value = "author", timeToLive = 3600) // 1 hora TTL
@Getter
@Setter
public class AuthorRedisDataModel implements AuthorDataModel {
    
    @Id
    private Long authorNumber;
    
    private long version;
    
    // Para Redis, vamos armazenar como String diretamente
    private String nameValue;
    
    private String bioValue;
    
    private String photoURI;

    protected AuthorRedisDataModel() {}

    public AuthorRedisDataModel(Long authorNumber, String name, String bio, String photoURI, long version) {
        this.authorNumber = authorNumber;
        this.nameValue = name;
        this.bioValue = bio;
        this.photoURI = photoURI;
        this.version = version;
    }

    @Override
    public String getName() {
        return this.nameValue;
    }

    @Override
    public void setName(String name) {
        this.nameValue = name;
    }

    @Override
    public String getBio() {
        return this.bioValue;
    }

    @Override
    public void setBio(String bio) {
        this.bioValue = bio;
    }
}
