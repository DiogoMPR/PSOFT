package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

@Getter
@Setter
@RedisHash("name")
public class NameRedisDataModel {
    private String name;

    protected NameRedisDataModel() {}

    public NameRedisDataModel(String name) {
        setName(name);
    }

    public void setName(String name) {
        if (name == null)
            throw new IllegalArgumentException("Name cannot be null");
        if (name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank, nor only white spaces");
        if (!StringUtilsCustom.isAlphanumeric(name))
            throw new IllegalArgumentException("Name can only contain alphanumeric characters");
        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
