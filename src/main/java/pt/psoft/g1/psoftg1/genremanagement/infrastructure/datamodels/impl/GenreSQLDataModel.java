package pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import org.springframework.context.annotation.Profile;

@Entity
@Table
public class GenreSQLDataModel {
    @Transient
    private final int GENRE_MAX_LENGTH = 100;

    @Id
    @Getter
    private String pk;

    @Size(min = 1, max = GENRE_MAX_LENGTH, message = "Genre name must be between 1 and 100 characters")
    @Column(unique=true, nullable=false, length = GENRE_MAX_LENGTH)
    @Getter
    private String genre;

    protected GenreSQLDataModel(){}

    public GenreSQLDataModel(String genre) {
        setGenre(genre);
    }

    public GenreSQLDataModel(String pk, String genre) {
        this.pk = pk;
        setGenre(genre);
    }

    public void setGenre(String genre) {
        if(genre == null)
            throw new IllegalArgumentException("Genre cannot be null");
        if(genre.isBlank())
            throw new IllegalArgumentException("Genre cannot be blank");
        if(genre.length() > GENRE_MAX_LENGTH)
            throw new IllegalArgumentException("Genre has a maximum of 100 characters");
        this.genre = genre;
    }

    @Override
    public String toString() {
        return genre;
    }
}
