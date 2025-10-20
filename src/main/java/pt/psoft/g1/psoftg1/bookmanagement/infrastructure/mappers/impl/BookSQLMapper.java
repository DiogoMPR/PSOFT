package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModelMapper;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreSQLMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.repositories.impl.relational.SpringDataGenreRepository;

@Component
public class BookSQLMapper implements BookDataModelMapper {

    private final SpringDataGenreRepository genreRepo;
    private final GenreSQLMapper genreMapper;
    private final AuthorRepository authorRepository;


    @Autowired
    public BookSQLMapper(SpringDataGenreRepository genreRepo, GenreSQLMapper genreMapper, AuthorRepository authorRepository) {
        this.genreRepo = genreRepo;
        this.genreMapper = genreMapper;
        this.authorRepository = authorRepository;
    }

    @Override
    public BookDataModel toDataModel(Book book) {
        if (book == null) return null;

        // authors -> numbers
        List<Long> authorNumbers = book.getAuthors() == null ? List.of()
                : book.getAuthors().stream()
                    .map(a -> a.getAuthorNumber())
                    .collect(Collectors.toList());

        String photoUri = null;
        try {
            if (book.getPhoto() != null && book.getPhoto().getPhotoFile() != null)
                photoUri = book.getPhoto().getPhotoFile().toString();
        } catch (Throwable ignored) {}

        long version = book.getVersion() == null ? 0L : book.getVersion();

        // --- NEW: resolve / reuse GenreSQLDataModel from DB ---
        GenreSQLDataModel genreDm = null;
        if (book.getGenre() != null) {
            String gname = book.getGenre().getGenre();
            if (gname != null) {
                Optional<GenreSQLDataModel> maybe = genreRepo.findByString(gname);
                if (maybe.isPresent()) {
                    genreDm = maybe.get();
                } else {
                    // no existing genre -> map and persist to ensure pk
                    GenreSQLDataModel unmapped = genreMapper.toDataModel(book.getGenre());
                    genreDm = genreRepo.save(unmapped);
                }
            } else {
                // fallback: map without persisting (should be rare)
                genreDm = genreMapper.toDataModel(book.getGenre());
            }
        }

        return new BookSQLDataModel(
                book.getPk(),
                book.getIsbn(),
                book.getTitle() == null ? null : book.getTitle().toString(),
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
        Genre genre = genreMapper.toModel(genreDm);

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