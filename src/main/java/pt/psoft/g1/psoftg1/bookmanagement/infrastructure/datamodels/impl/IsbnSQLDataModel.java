package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.io.Serializable;

@Profile("jpa")
@Primary
@Entity
@Embeddable
@EqualsAndHashCode
public class IsbnSQLDataModel implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long isbnId;

    @NotNull
    @Size(min = 10, max = 13)
    @Column(name = "ISBN", length = 16, unique = true, nullable = false)
    private String isbn;

    public IsbnSQLDataModel(String isbn) {
        setIsbn(isbn);
    }

    protected IsbnSQLDataModel() {}

    // Getters
    public String getIsbn() {
        return isbn;
    }

    // Setters
    private void setIsbn(String isbn) {
        this.isbn = isbn;
    }
}
