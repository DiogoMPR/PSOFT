package pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import lombok.Getter;
import lombok.NoArgsConstructor;

@RedisHash("Genre")
@NoArgsConstructor
public class GenreRedisDataModel {

    @Id
    @Getter
    private String id; // redis key

    @Getter
    private Long pk;

    @Getter
    private String genre;

    public GenreRedisDataModel(Long pk, String genre) {
        this.pk = pk;
        this.genre = genre;
        this.id = pk != null ? String.valueOf(pk) : null;
    }

    public void setPk(Long pk) {
        this.pk = pk;
        this.id = pk != null ? String.valueOf(pk) : null;
    }

    public void setGenre(String genre) { this.genre = genre; }
}
