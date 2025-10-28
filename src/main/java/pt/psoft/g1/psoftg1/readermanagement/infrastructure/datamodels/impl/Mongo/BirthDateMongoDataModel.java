package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;

/**
 * MongoDB representation of the {@link pt.psoft.g1.psoftg1.readermanagement.model.BirthDate} value object.
 * <p>
 * This class serves as an embedded data model for storing a reader’s birth date
 * in a MongoDB document. It mirrors the structure and validation requirements
 * of the domain model but focuses only on persistence-level concerns.
 * </p>
 */
@Profile("mongodb")
public class BirthDateMongoDataModel {

    /** The reader’s birth date. */
    @Field("birthDate")
    private LocalDate birthDate;

    /** Default constructor required by MongoDB. */
    public BirthDateMongoDataModel() {
    }

    /**
     * Constructs a {@code BirthDateMongoDataModel} with the specified date.
     *
     * @param birthDate the birth date to store
     */
    public BirthDateMongoDataModel(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    /**
     * Returns the stored birth date.
     *
     * @return the birth date
     */
    public LocalDate getBirthDate() {
        return birthDate;
    }

    /**
     * Sets the stored birth date.
     *
     * @param birthDate the birth date to set
     */
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
}
