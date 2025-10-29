package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameRedisDataModel;


@RedisHash(value = "author", timeToLive = 3600)
@Getter
@Setter
public class AuthorRedisDataModel implements AuthorDataModel {

    @Id
    private String authorNumber;
    private Long version;
    private NameRedisDataModel name;
    private BioRedisDataModel bio;
    private String photoURI;

    protected AuthorRedisDataModel() {}

    public AuthorRedisDataModel(String authorNumber, String name, String bio, String photoURI, Long version) {
        this.authorNumber = authorNumber;
        this.name = name != null ? new NameRedisDataModel(name) : null;
        this.bio = bio != null ? new BioRedisDataModel(bio) : null;
        this.photoURI = photoURI;
        this.version = version != null ? version : 0L;
    }

    public String getNameValue() {
        return name != null ? name.toString() : null;
    }

    public String getBioValue() {
        return bio != null ? bio.toString() : null;
    }

    @Override
    public String getAuthorNumber() { return authorNumber; }
    @Override
    public Long getVersion() { return version; }
    @Override
    public String getName() { return name != null ? name.toString() : null; }
    @Override
    public String getBio() { return bio != null ? bio.toString() : null; }
    @Override
    public String getPhotoURI() { return photoURI; }
}
