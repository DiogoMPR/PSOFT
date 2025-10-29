package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;

import java.util.ArrayList;
import java.util.List;

@RedisHash(value = "book", timeToLive = 3600)
@Getter
@Setter
public class BookRedisDataModel {

    @Id
    private String pk;

    @Indexed
    private IsbnRedisDataModel isbn;

    private TitleRedisDataModel title;
    private DescriptionRedisDataModel description;

    private GenreRedisDataModel genre;

    private List<AuthorRedisDataModel> authors = new ArrayList<>();

    private String photoURI;
    private Long version;

    protected BookRedisDataModel() {}

    public BookRedisDataModel(String pk, IsbnRedisDataModel isbn, TitleRedisDataModel title, DescriptionRedisDataModel description,
                              GenreRedisDataModel genre, List<AuthorRedisDataModel> authors, String photoURI, Long version) {
        this.pk = pk;
        this.isbn = isbn;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.authors = authors != null ? authors : new ArrayList<>();
        this.photoURI = photoURI;
        this.version = version != null ? version : 0L;
    }

    // Métodos auxiliares para interface comum
    public String getTitle() {
        return title != null ? title.toString() : null;
    }

    public String getDescription() {
        return description != null ? description.toString() : null;
    }
}
