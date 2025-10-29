package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.ReaderMongoDataModel;

import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB data model for storing reader details.
 * <p>
 * This class represents the MongoDB document equivalent of the
 * {@link pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails} domain entity.
 * </p>
 */
@Getter
@Setter
@Profile("mongodb")
@Document(collection = "reader_details")
public class ReaderDetailsMongoDataModel {

    /** Unique MongoDB identifier. */
    @Id
    private String id;

    /** Version field for optimistic locking. */
    @Field("version")
    private Long version;

    /** Embedded reader document reference (user information). */
    @Field("reader")
    private ReaderMongoDataModel reader;

    /** Reader number (unique per reader). */
    @Field("readerNumber")
    private ReaderNumberMongoDataModel readerNumber;

    /** Reader’s birth date. */
    @Field("birthDate")
    private BirthDateMongoDataModel birthDate;

    /** Reader’s phone number. */
    @Field("phoneNumber")
    private PhoneNumberMongoDataModel phoneNumber;

    /** Reader’s consent to GDPR. */
    @Field("gdprConsent")
    private boolean gdprConsent;

    /** Reader’s consent for marketing communications. */
    @Field("marketingConsent")
    private boolean marketingConsent;

    /** Reader’s consent for sharing data with third parties. */
    @Field("thirdPartySharingConsent")
    private boolean thirdPartySharingConsent;

    /** URI or path to the reader’s photo. */
    @Field("photoURI")
    private String photoURI;

    /** List of reader’s genre interests. */
    @Field("interestList")
    private List<GenreMongoDataModel> interestList = new ArrayList<>();

    /** Default constructor required by MongoDB. */
    public ReaderDetailsMongoDataModel() {
    }

    /**
     * Full constructor for MongoDB reader details data model.
     *
     * @param id                      MongoDB identifier
     * @param version                 entity version
     * @param reader                  embedded reader data model
     * @param readerNumber            unique reader number
     * @param birthDate               birth date data model
     * @param phoneNumber             phone number data model
     * @param gdprConsent             GDPR consent flag
     * @param marketingConsent        marketing consent flag
     * @param thirdPartySharingConsent third-party sharing consent flag
     * @param photoURI                URI to reader’s photo
     * @param interestList            list of interested genres
     */
    public ReaderDetailsMongoDataModel(
            String id,
            Long version,
            ReaderMongoDataModel reader,
            ReaderNumberMongoDataModel readerNumber,
            BirthDateMongoDataModel birthDate,
            PhoneNumberMongoDataModel phoneNumber,
            boolean gdprConsent,
            boolean marketingConsent,
            boolean thirdPartySharingConsent,
            String photoURI,
            List<GenreMongoDataModel> interestList
    ) {
        this.id = id;
        this.version = version;
        this.reader = reader;
        this.readerNumber = readerNumber;
        this.birthDate = birthDate;
        this.phoneNumber = phoneNumber;
        this.gdprConsent = gdprConsent;
        this.marketingConsent = marketingConsent;
        this.thirdPartySharingConsent = thirdPartySharingConsent;
        this.photoURI = photoURI;
        this.interestList = (interestList != null) ? interestList : new ArrayList<>();
    }
}
