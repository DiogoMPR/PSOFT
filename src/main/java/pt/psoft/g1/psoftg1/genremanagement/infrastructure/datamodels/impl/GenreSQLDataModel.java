package pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreDataModel;

@Profile("jpa")
@Primary
@Entity
@Table(name = "Genre")
public class GenreSQLDataModel implements GenreDataModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long pk;

    @Size(min = 1, max = Genre.GENRE_MAX_LENGTH, message = "Genre name must be between 1 and 100 characters")
    @Column(unique = true, nullable = false, length = Genre.GENRE_MAX_LENGTH)
    @Getter
    private String genre;

    protected GenreSQLDataModel() { }

    public GenreSQLDataModel(String genre) { setGenre(genre); }

    // setter used by mapper when converting back
    public void setPk(Long pk) { this.pk = pk; }

    public Long getPk() { return pk; }

    // tornar público para cumprir a interface
    public void setGenre(String genre) { this.genre = genre; }
}
