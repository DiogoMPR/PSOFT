package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB representation of the {@link pt.psoft.g1.psoftg1.readermanagement.model.PhoneNumber} value object.
 * <p>
 * This class is used to persist a reader’s phone number within a MongoDB document.
 * It contains only persistence-related data and no business logic or validation.
 * </p>
 */
@Profile("mongodb")

public class PhoneNumberMongoDataModel {

    /** The reader’s phone number. */
    @Field("phoneNumber")
    private String phoneNumber;

    /** Default constructor required by MongoDB. */
    public PhoneNumberMongoDataModel() {
    }

    /**
     * Constructs a {@code PhoneNumberMongoDataModel} with the specified phone number.
     *
     * @param phoneNumber the phone number to store
     */
    public PhoneNumberMongoDataModel(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Returns the stored phone number.
     *
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Sets the stored phone number.
     *
     * @param phoneNumber the phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
