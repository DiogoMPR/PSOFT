package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModelMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Profile({"jpa", "jpa_redis"})
@RequiredArgsConstructor
public class BookSQLMapper implements BookDataModelMapper {

    private final GenreRepository genreRepository;
    private final AuthorRepository authorRepository;
    private final GenreSQLMapper genreSQLMapper;

    @Override
    public BookDataModel toDataModel(Book book) {
        if (book == null) return null;

        List<Long> authorNumbers = book.getAuthors().stream()
                .map(Author::getAuthorNumber)
                .collect(Collectors.toList());

        String photoUri = null;
        if (book.getPhoto() != null && book.getPhoto().getPhotoFile() != null) {
            photoUri = book.getPhoto().getPhotoFile().toString();
        }

        Long versionObj = book.getVersion();
        long version = versionObj == null ? 0L : versionObj;

        GenreSQLDataModel genreDm = genreSQLMapper.toDataModel(book.getGenre());

        return new BookSQLDataModel(
                book.getPk(),
                book.getIsbn(),
                book.getTitle().toString(),
                book.getDescription(),
                genreDm,
                authorNumbers,
                photoUri,
                version
        );
    }

    @Override
    public Book toDomain(BookDataModel dataModel) {
        if (dataModel == null) return null;

        // converter GenreSQLDataModel -> Genre (domain)
        GenreSQLDataModel genreDm = (GenreSQLDataModel) dataModel.getGenre();
        Genre genre = genreSQLMapper.toModel(genreDm);

        List<Author> authors = new ArrayList<>();
        if (dataModel.getAuthorNumbers() != null) {
            for (Long authorNumber : dataModel.getAuthorNumbers()) {
                authorRepository.findByAuthorNumber(authorNumber)
                        .ifPresent(authors::add);
            }
        }

        // Se não houver autores resolvidos, não construir o Book (evita IllegalArgumentException)
        if (authors.isEmpty()) {
            // devolve null e deixa o repositório decidir o que fazer (opcional: log)
            return null;
        }

        Book book = new Book(
                dataModel.getIsbn(),
                dataModel.getTitle(),
                dataModel.getDescription(),
                genre,
                authors,
                dataModel.getPhotoURI()
        );

        book.setPk(dataModel.getPk());
        book.setVersion(dataModel.getVersion());

        return book;
    }
}