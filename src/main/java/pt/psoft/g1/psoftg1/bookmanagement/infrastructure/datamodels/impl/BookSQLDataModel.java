package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pt.psoft.g1.psoftg1.bookmanagement.repositories.BookDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreDataModel;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "book")
@Getter
@Setter
public class BookSQLDataModel implements BookDataModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "PK")
    private Long pk;

    @Version
    private long version;

    @Column(name = "ISBN", nullable = false, unique = true, length = 16)
    private String isbn;

    @Column(name = "TITLE", nullable = false, length = 128)
    private String title;

    @Column(name = "DESCRIPTION", length = 4096)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "GENRE_PK", nullable = false)
    private GenreSQLDataModel genre;

    @ElementCollection
    @CollectionTable(name = "BOOK_AUTHORS", joinColumns = @JoinColumn(name = "BOOK_PK"))
    @Column(name = "AUTHOR_NUMBER")
    private List<Long> authorNumbers = new ArrayList<>();

    @Column(name = "PHOTO_URI")
    private String photoURI;

    protected BookSQLDataModel() {}

    public BookSQLDataModel(Long pk, String isbn, String title, String description,
                            GenreSQLDataModel genre, List<Long> authorNumbers, String photoURI, long version) {
        this.pk = pk;
        this.isbn = isbn;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.authorNumbers = authorNumbers != null ? authorNumbers : new ArrayList<>();
        this.photoURI = photoURI;
        this.version = version;
    }

    @Override
    public GenreDataModel getGenre() {
        return this.genre;
    }

    @Override
    public void setGenre(GenreDataModel genre) {
        this.genre = (GenreSQLDataModel) genre;
    }
}
