package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB data model representation of {@link pt.psoft.g1.psoftg1.lendingmanagement.model.Fine}.
 * <p>
 * This class defines how a fine is stored in the MongoDB collection,
 * including its daily fine rate, total fine value in cents,
 * and the associated lending reference.
 * </p>
 *
 * <p>Used internally by the persistence layer.</p>
 */
@Profile("mongodb")
@Document(collection = "fine")
public class FineMongoDataModel {

    /** Unique identifier of the fine in MongoDB. */
    @Id
    private String id;

    /** Fine value applied per day, in cents. */
    @PositiveOrZero
    private int fineValuePerDayInCents;

    /** Total fine value, in euro cents. */
    @PositiveOrZero
    private int centsValue;

    /** Reference to the associated lending (by ID). */
    private String lendingId;

    /**
     * Constructs a new {@link FineMongoDataModel} based on the given parameters.
     *
     * @param fineValuePerDayInCents fine amount applied per day
     * @param centsValue             total fine value in cents
     * @param lendingId              ID of the associated lending
     */
    public FineMongoDataModel(int fineValuePerDayInCents, int centsValue, String lendingId) {
        this.fineValuePerDayInCents = fineValuePerDayInCents;
        this.centsValue = centsValue;
        this.lendingId = lendingId;
    }
}
