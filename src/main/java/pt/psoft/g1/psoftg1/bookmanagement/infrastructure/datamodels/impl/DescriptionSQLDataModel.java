package pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.io.Serializable;

@Profile("jpa")
@Primary
@Entity
@Embeddable
public class DescriptionSQLDataModel implements Serializable {

    private static final int DESC_MAX_LENGTH = 4096;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long descriptionId;

    @Size(max = DESC_MAX_LENGTH)
    @Column(length = DESC_MAX_LENGTH)
    private String description;

    public DescriptionSQLDataModel(String description) {
        setDescription(description);
    }

    protected DescriptionSQLDataModel() {}

    // Getters
    public String getDescription() {
        return description;
    }

    // Setters
    private void setDescription(String description) {
        this.description = description;
    }
}
