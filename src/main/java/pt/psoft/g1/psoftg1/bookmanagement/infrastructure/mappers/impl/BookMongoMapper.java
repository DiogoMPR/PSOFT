package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.authormanagement.model.Author;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorRepository;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.DescriptionMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.IsbnMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.TitleMongoDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.model.Book;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModelMapper;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreMongoMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * {@code BookMongoMapper} is the MongoDB-specific implementation responsible for converting
 * between the domain model {@link Book} and its persistence representation {@link BookMongoDataModel}.
 *
 * <p>This class handles the mapping of all book-related data between the application's
 * core domain and the MongoDB data layer, including authors, genre, and versioning.</p>
 *
 * <p>It is only active under the {@code mongodb} Spring profile.</p>
 *
 * <h3>Responsibilities:</h3>
 * <ul>
 *   <li>Convert {@link Book} objects into {@link BookMongoDataModel} instances for persistence.</li>
 *   <li>Convert {@link BookMongoDataModel} documents back into {@link Book} domain entities.</li>
 *   <li>Resolve related entities such as {@link Author} and {@link Genre} through repositories.</li>
 * </ul>
 */
@Component
@Profile("mongodb")
@RequiredArgsConstructor
public class BookMongoMapper {
    private final AuthorRepository authorRepository;
    private final GenreMongoMapper genreMongoMapper;

    /**
     * Converts a {@link Book} domain model into its corresponding MongoDB
     * persistence model {@link BookMongoDataModel}.
     *
     * <p>This process includes:</p>
     * <ul>
     *   <li>Mapping authors to their numeric identifiers.</li>
     *   <li>Converting embedded value objects (ISBN, title, description).</li>
     *   <li>Mapping the associated genre via {@link GenreMongoMapper}.</li>
     *   <li>Translating the domain photo URI and version.</li>
     * </ul>
     *
     * @param book the domain model instance to convert
     * @return a {@link BookMongoDataModel} ready to be persisted in MongoDB,
     *         or {@code null} if the input book is {@code null}
     */
    public BookMongoDataModel toDataModel(Book book) {
        if (book == null) return null;

        List<String> authorNumbers = book.getAuthors() != null
                ? book.getAuthors().stream()
                .map(Author::getAuthorNumber)
                .collect(Collectors.toList())
                : new ArrayList<>();

        String photoUri = null;
        if (book.getPhoto() != null && book.getPhoto().getPhotoFile() != null) {
            photoUri = book.getPhoto().getPhotoFile().toString();
        }

        Long versionObj = book.getVersion();
        long version = versionObj == null ? 0L : versionObj;

        GenreMongoDataModel genreDm = genreMongoMapper.toDataModel(book.getGenre());

        return new BookMongoDataModel(
                book.getPk() != null ? book.getPk().toString() : null,
                new IsbnMongoDataModel(book.getIsbn()),
                new TitleMongoDataModel(book.getTitle().toString()),
                new DescriptionMongoDataModel(book.getDescription()),
                genreDm,
                authorNumbers,
                photoUri,
                version
        );
    }

    /**
     * Converts a MongoDB persistence model {@link BookMongoDataModel}
     * back into its corresponding domain model {@link Book}.
     *
     * <p>This process includes:</p>
     * <ul>
     *   <li>Resolving author references using {@link AuthorRepository}.</li>
     *   <li>Mapping the genre using {@link GenreMongoMapper}.</li>
     *   <li>Handling null or missing data safely.</li>
     * </ul>
     *
     * @param mongoDm the MongoDB data model to convert
     * @return the corresponding domain {@link Book} instance,
     *         or {@code null} if the input data model is {@code null}
     *         or has no resolved authors
     */
    public Book toDomain(BookMongoDataModel mongoDm) {
        if (mongoDm == null) return null;

        Genre genre = genreMongoMapper.toDomain(mongoDm.getGenre());

        List<Author> authors = new ArrayList<>();
        if (mongoDm.getAuthorNumbers() != null) {
            for (String authorNumber : mongoDm.getAuthorNumbers()) {
                authorRepository.findByAuthorNumber(authorNumber)
                        .ifPresent(authors::add);
            }
        }

        String isbn = mongoDm.getIsbn() != null ? mongoDm.getIsbn().getIsbn() : null;
        String title = mongoDm.getTitle() != null ? mongoDm.getTitle().getTitle() : null;
        String description = mongoDm.getDescription() != null ? mongoDm.getDescription().getDescription() : null;

        Book book = new Book(
                isbn,
                title,
                description,
                genre,
                authors,
                mongoDm.getPhotoURI()
        );

        try {
            if (mongoDm.getId() != null) {
                book.setPk(mongoDm.getId());
            }
        } catch (NumberFormatException ignored) {}

        book.setVersion(mongoDm.getVersion());

        return book;
    }
}
