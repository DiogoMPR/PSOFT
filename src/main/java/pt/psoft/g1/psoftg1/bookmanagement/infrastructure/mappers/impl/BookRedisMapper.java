package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookRedisDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModelMapper;

import java.util.stream.Collectors;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class BookRedisMapper implements BookDataModelMapper {
    
    @Override
    public BookDataModel toDataModel(Book book) {
        if (book == null) return null;

        String photoUri = null;
        if (book.getPhoto() != null && book.getPhoto().getPhotoFile() != null) {
            photoUri = book.getPhoto().getPhotoFile().toString();
        }

        return new BookRedisDataModel(
                book.getPk(),
                book.getIsbn(),
                book.getTitle().toString(),
                book.getDescription(),
                book.getGenre().toString(),
                book.getAuthors().stream()
                        .map(Author::getAuthorNumber)
                        .collect(Collectors.toList()),
                photoUri,
                book.getVersion()
        );
    }

    @Override
    public Book toDomain(BookDataModel dataModel) {
        throw new UnsupportedOperationException("Redis cache does not support full domain reconstruction. Use SQL mapper.");
    }
}
