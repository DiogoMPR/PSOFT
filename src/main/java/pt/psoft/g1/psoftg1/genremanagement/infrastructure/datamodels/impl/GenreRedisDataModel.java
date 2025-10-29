package pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@RedisHash("Genre")
@NoArgsConstructor
@Getter
@Setter
public class GenreRedisDataModel {

    @Id
    private String id; // redis key

    private String pk;

    private String genre;

    public GenreRedisDataModel(String pk, String genre) {
        setPk(pk);
        setGenre(genre);
        this.id = pk != null ? String.valueOf(pk) : null;
    }

    public void setGenre(String genre) {
        int GENRE_MAX_LENGTH = 100;
        if (genre == null)
            throw new IllegalArgumentException("Genre cannot be null");
        if (genre.isBlank())
            throw new IllegalArgumentException("Genre cannot be blank");
        if (genre.length() > GENRE_MAX_LENGTH)
            throw new IllegalArgumentException("Genre has a maximum of 100 characters");
        this.genre = genre;
    }

    @Override
    public String toString() {
        return genre;
    }
}
