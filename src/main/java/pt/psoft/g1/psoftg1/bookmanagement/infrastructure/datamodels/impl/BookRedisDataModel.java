package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreDataModel;

import java.util.ArrayList;
import java.util.List;

@RedisHash(value = "book", timeToLive = 3600)
@Getter
@Setter
public class BookRedisDataModel implements BookDataModel {

    @Id
    private Long pk;

    private String isbn;
    private String title;
    private String description;
    // mantemos string para cache, mas expomos a API via GenreDataModel
    private String genre;
    private List<Long> authorNumbers = new ArrayList<>();
    private String photoURI;
    private long version;

    protected BookRedisDataModel() {}

    public BookRedisDataModel(Long pk, String isbn, String title, String description,
                              String genre, List<Long> authorNumbers, String photoURI, long version) {
        this.pk = pk;
        this.isbn = isbn;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.authorNumbers = authorNumbers != null ? authorNumbers : new ArrayList<>();
        this.photoURI = photoURI;
        this.version = version;
    }

    // adaptar a API do BookDataModel -> converte entre String e GenreDataModel
    @Override
    public GenreDataModel getGenre() {
        if (this.genre == null) return null;
        // devolve um objecto leve que implementa GenreDataModel (reaproveita GenreSQLDataModel ctor)
        return new GenreSQLDataModel(this.genre);
    }

    @Override
    public void setGenre(GenreDataModel genreDm) {
        this.genre = genreDm == null ? null : genreDm.getGenre();
    }
}
