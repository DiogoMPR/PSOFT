package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

@Getter
@Setter
@RedisHash("description")
public class DescriptionRedisDataModel {
    private String description;

    protected DescriptionRedisDataModel() {}

    public DescriptionRedisDataModel(String description) {
        setDescription(description);
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            this.description = null;
        } else if (description.length() > 4096) {
            throw new IllegalArgumentException("Description has a maximum of 4096 characters");
        } else {
            this.description = StringUtilsCustom.sanitizeHtml(description);
        }
    }

    @Override
    public String toString() {
        return this.description;
    }
}
