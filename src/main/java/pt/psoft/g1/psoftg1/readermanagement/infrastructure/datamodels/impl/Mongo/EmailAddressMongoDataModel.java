package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB representation of the {@link pt.psoft.g1.psoftg1.readermanagement.model.EmailAddress} value object.
 * <p>
 * This class is used to persist a reader’s email address within a MongoDB document.
 * It contains only persistence-related data and no business logic or validation.
 * </p>
 */
@Profile("mongodb")
public class EmailAddressMongoDataModel {

    /** The reader’s email address. */
    @Field("address")
    private String address;

    /** Default constructor required by MongoDB. */
    public EmailAddressMongoDataModel() {
    }

    /**
     * Constructs a {@code EmailAddressMongoDataModel} with the specified address.
     *
     * @param address the email address to store
     */
    public EmailAddressMongoDataModel(String address) {
        this.address = address;
    }

    /**
     * Returns the stored email address.
     *
     * @return the email address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the stored email address.
     *
     * @param address the email address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }
}
