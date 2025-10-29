package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

import pt.psoft.g1.psoftg1.authormanagement.infrastructure.repositories.impl.relational.SpringDataAuthorRepository;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.mappers.impl.AuthorSQLMapper;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational.SpringDataGenreRepository;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.shared.model.Photo;

@Component
@Profile({"jpa", "jpa_redis"})
public class BookSQLMapper {

    private final SpringDataGenreRepository genreRepo;
    private final GenreSQLMapper genreMapper;
    private final SpringDataAuthorRepository authorRepo;
    private final AuthorSQLMapper authorMapper;

    @Autowired
    public BookSQLMapper(SpringDataGenreRepository genreRepo, 
                         GenreSQLMapper genreMapper,
                         SpringDataAuthorRepository authorRepo,
                         AuthorSQLMapper authorMapper) {
        this.genreRepo = genreRepo;
        this.genreMapper = genreMapper;
        this.authorRepo = authorRepo;
        this.authorMapper = authorMapper;
    }

    public BookSQLDataModel toDataModel(Book book) {
        if (book == null) return null;

        // Photo
        String photoUri = null;
        try {
            Photo p = book.getPhoto();
            if (p != null && p.getPhotoFile() != null) {
                photoUri = p.getPhotoFile();
            }
        } catch (Exception ignored) {}

        GenreSQLDataModel genreDm = null;
        if (book.getGenre() != null) {
            String gname = book.getGenre().getGenre();
            if (gname != null) {
                Optional<GenreSQLDataModel> maybe = genreRepo.findByString(gname);
                if (maybe.isPresent()) {
                    genreDm = maybe.get();
                } else {
                    GenreSQLDataModel unmapped = (GenreSQLDataModel) genreMapper.toDataModel(book.getGenre());
                    genreDm = genreRepo.save(unmapped);
                }
            }
        }

        List<AuthorSQLDataModel> authorDataModels = new ArrayList<>();
        if (book.getAuthors() != null) {
            for (Author author : book.getAuthors()) {
                if (author.getAuthorNumber() != null) {
                    Optional<AuthorSQLDataModel> authorOpt = authorRepo.findByAuthorNumber(author.getAuthorNumber());
                    if (authorOpt.isPresent()) {
                        authorDataModels.add(authorOpt.get());
                    } else {
                        AuthorSQLDataModel newAuthor = (AuthorSQLDataModel) authorMapper.toDataModel(author);
                        authorDataModels.add(authorRepo.save(newAuthor));
                    }
                } else {
                    AuthorSQLDataModel newAuthor = (AuthorSQLDataModel) authorMapper.toDataModel(author);
                    authorDataModels.add(authorRepo.save(newAuthor));
                }
            }
        }

        BookSQLDataModel dataModel = new BookSQLDataModel(
                book.getIsbn(),
                book.getTitle() != null ? book.getTitle().toString() : null,
                book.getDescription(),
                genreDm,
                authorDataModels,
                photoUri
        );

        if (book.getPk() != null) {
            dataModel.setPk(book.getPk());
        }

        return dataModel;
    }

    public Book toDomain(BookSQLDataModel dataModel) {
        if (dataModel == null) return null;

        Genre genre = null;
        if (dataModel.getGenre() != null) {
            genre = genreMapper.toDomain(dataModel.getGenre());
        }

        List<Author> authors = new ArrayList<>();
        if (dataModel.getAuthors() != null) {
            for (AuthorSQLDataModel authorDm : dataModel.getAuthors()) {
                Author author = authorMapper.toDomain(authorDm);
                if (author != null) authors.add(author);
            }
        }
        if (authors.isEmpty()) return null;

        String isbn = dataModel.getIsbn();
        String title = dataModel.getTitle() != null ? dataModel.getTitle().toString() : null;
        String description = dataModel.getDescription();

        String photoUri = null;
        try {
            Photo p = dataModel.getPhoto();
            if (p != null) photoUri = p.getPhotoFile();
        } catch (Exception ignored) {}

        Book book = new Book(
                isbn,
                title,
                description,
                genre,
                authors,
                photoUri
        );
        try { book.setPk(dataModel.getPk()); } catch (Exception ignored) {}
        try { book.setVersion(dataModel.getVersion()); } catch (Exception ignored) {}

        return book;
    }
}