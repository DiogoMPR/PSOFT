package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

@Getter
@Setter
@RedisHash("title")
public class TitleRedisDataModel {
    private String title;

    protected TitleRedisDataModel() {}

    public TitleRedisDataModel(String title) {
        setTitle(title);
    }

    public void setTitle(String title) {
        if (title == null)
            throw new IllegalArgumentException("Title cannot be null");
        if (title.isBlank())
            throw new IllegalArgumentException("Title cannot be blank");
        if (title.length() > 128)
            throw new IllegalArgumentException("Title has a maximum of 128 characters");
        this.title = title.strip();
    }

    @Override
    public String toString() {
        return this.title;
    }
}