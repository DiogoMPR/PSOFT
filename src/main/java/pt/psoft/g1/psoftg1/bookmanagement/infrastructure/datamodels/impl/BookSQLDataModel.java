package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl.Relational.AuthorSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.shared.model.EntityWithPhoto;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Book", uniqueConstraints = {
        @UniqueConstraint(name = "uc_book_isbn", columnNames = {"ISBN"})
})
public class BookSQLDataModel extends EntityWithPhoto {

    @Id
    @Getter
    String pk;

    @Version
    @Getter
    private Long version;

    @Embedded
    IsbnSQLDataModel isbn;

    @Getter
    @Embedded
    @NotNull
    TitleSQLDataModel title;

    @Getter
    @ManyToOne
    @NotNull
    GenreSQLDataModel genre;

    @Getter
    @ManyToMany
    @JoinTable(
            name = "book_authors",
            joinColumns = @JoinColumn(name = "book_pk", referencedColumnName = "pk"),
            inverseJoinColumns = @JoinColumn(name = "author_number", referencedColumnName = "AUTHOR_NUMBER")
    )
    private List<AuthorSQLDataModel> authors = new ArrayList<>();

    @Embedded
    DescriptionSQLDataModel description;

    public void setPk(String pk){
        this.pk = pk;
    }
    private void setTitle(String title) {this.title = new TitleSQLDataModel(title);}

    private void setIsbn(String isbn) {
        this.isbn = new IsbnSQLDataModel(isbn);
    }

    private void setDescription(String description) {this.description = new DescriptionSQLDataModel(description); }

    private void setGenre(GenreSQLDataModel genre) {this.genre = genre; }

    private void setAuthors(List<AuthorSQLDataModel> authors) {this.authors = authors; }

    public String getDescription(){ return this.description.toString(); }

    public BookSQLDataModel(String isbn, String title, String description, GenreSQLDataModel genre, List<AuthorSQLDataModel> authors, String photoURI) {
        setTitle(title);
        setIsbn(isbn);
        if(description != null)
            setDescription(description);
        if(genre==null)
            throw new IllegalArgumentException("Genre cannot be null");
        setGenre(genre);
        if(authors == null)
            throw new IllegalArgumentException("Author list is null");
        if(authors.isEmpty())
            throw new IllegalArgumentException("Author list is empty");

        setAuthors(authors);
        setPhotoInternal(photoURI);
    }

    protected BookSQLDataModel() {
        // got ORM only
    }

    public String getIsbn(){
        return this.isbn.toString();
    }
}
