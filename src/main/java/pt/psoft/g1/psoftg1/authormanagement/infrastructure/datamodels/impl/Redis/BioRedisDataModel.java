package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

@Getter
@Setter
@RedisHash("bio")
public class BioRedisDataModel {
    private String bio;

    protected BioRedisDataModel() {}

    public BioRedisDataModel(String bio) {
        setBio(bio);
    }

    public void setBio(String bio) {
        if (bio == null)
            throw new IllegalArgumentException("Bio cannot be null");
        if (bio.isBlank())
            throw new IllegalArgumentException("Bio cannot be blank");
        if (bio.length() > 4096)
            throw new IllegalArgumentException("Bio has a maximum of 4096 characters");
        this.bio = StringUtilsCustom.sanitizeHtml(bio);
    }

    @Override
    public String toString() {
        return this.bio;
    }
}