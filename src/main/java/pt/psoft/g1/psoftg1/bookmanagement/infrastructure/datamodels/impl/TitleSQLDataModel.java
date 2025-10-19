package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.io.Serializable;

@Profile("jpa")
@Primary
@Entity
@Embeddable
@EqualsAndHashCode
public class TitleSQLDataModel implements Serializable {

    private static final int TITLE_MAX_LENGTH = 128;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long titleId;

    @NotBlank(message = "Title cannot be blank")
    @Size(min = 1, max = TITLE_MAX_LENGTH)
    @Column(name = "TITLE", length = TITLE_MAX_LENGTH, nullable = false)
    @Getter
    private String title;

    protected TitleSQLDataModel() {}

    public TitleSQLDataModel(String title) {
        this.title = title;
    }
}
