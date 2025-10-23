package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Redis.AuthorRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.*;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

import java.util.List;
import java.util.stream.Collectors;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class BookRedisMapper {

    public BookRedisDataModel toDataModel(Book book) {
        if (book == null) return null;

        String photoUri = null;
        if (book.getPhoto() != null && book.getPhoto().getPhotoFile() != null) {
            photoUri = book.getPhoto().getPhotoFile();
        }

        // Mapear autores para AuthorRedisDataModel
        List<AuthorRedisDataModel> authorRedisList = null;
        if (book.getAuthors() != null) {
            authorRedisList = book.getAuthors().stream()
                    .map(author -> new AuthorRedisDataModel(author.getAuthorNumber(), author.getName() != null ? author.getName().toString() : null, author.getBio(), null, author.getVersion()))
                    .collect(Collectors.toList());
        }

        // Mapear género para GenreRedisDataModel
        GenreRedisDataModel genreRedis = null;
        Genre genre = book.getGenre();
        if (genre != null) {
            genreRedis = new GenreRedisDataModel(genre.getPk(), genre.getGenre());
        }

        return new BookRedisDataModel(
                book.getPk(),
                new IsbnRedisDataModel(book.getIsbn()),
                book.getTitle() != null ? new TitleRedisDataModel(book.getTitle().toString()) : null,
                book.getDescription() != null ? new DescriptionRedisDataModel(book.getDescription()) : null,
                genreRedis,
                authorRedisList,
                photoUri,
                book.getVersion()
        );
    }

    public Book toDomain(BookRedisDataModel dataModel) {
        throw new UnsupportedOperationException("Redis cache does not support full domain reconstruction. Use SQL mapper.");
    }
}
