package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pt.psoft.g1.psoftg1.exceptions.ConflictException;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.services.UpdateReaderRequest;
import pt.psoft.g1.psoftg1.shared.model.EntityWithPhoto;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.PhotoDataModel;


import java.nio.file.InvalidPathException;
import java.util.List;

@Entity
@Table(name = "READER_DETAILS")
public class ReaderDetailsSQLDataModel extends EntityWithPhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long pk;

    @Getter
    @Setter
    @OneToOne
    private ReaderSQLDataModel reader;

    private ReaderNumberSQLDataModel readerNumber;

    @Embedded
    @Getter
    private BirthDateSQLDataModel birthDate;

    @Embedded
    private PhoneNumberSQLDataModel phoneNumber;

    @Setter
    @Getter
    @Basic
    private boolean gdprConsent;

    @Setter
    @Basic
    @Getter
    private boolean marketingConsent;

    @Setter
    @Basic
    @Getter
    private boolean thirdPartySharingConsent;

    @Version
    @Getter
    private Long version;

    @Getter
    @Setter
    @ManyToMany
    private List<GenreSQLDataModel> interestList;

    public ReaderDetailsSQLDataModel(
            ReaderNumberSQLDataModel readerNumber,
            ReaderSQLDataModel reader,
            BirthDateSQLDataModel birthDate,
            PhoneNumberSQLDataModel phoneNumber,
            boolean gdprConsent,
            boolean marketingConsent,
            boolean thirdPartySharingConsent,
            PhotoDataModel photo,
            List<GenreSQLDataModel> interestList
    ) {
        this.readerNumber = readerNumber;
        this.reader = reader;
        this.birthDate = birthDate;
        this.phoneNumber = phoneNumber;
        this.gdprConsent = gdprConsent;
        this.marketingConsent = marketingConsent;
        this.thirdPartySharingConsent = thirdPartySharingConsent;
        setPhotoInternal(photo != null ? photo.getPhotoFile() : null);
        this.interestList = interestList;
    }

    private void setPhoneNumber(PhoneNumberSQLDataModel number) {
        if(number != null) {
            this.phoneNumber = number;
        }
    }

    private void setReaderNumber(ReaderNumberSQLDataModel readerNumber) {
        if(readerNumber != null) {
            this.readerNumber = readerNumber;
        }
    }

    private void setBirthDate(BirthDateSQLDataModel date) {
        if(date != null) {
            this.birthDate = date;
        }
    }
    
    public String getReaderNumber(){
        return this.readerNumber.toString();
    }

    public String getPhoneNumber() {
        return this.phoneNumber != null ? this.phoneNumber.getPhoneNumber() : null;
    }

    public Long getPk() {
        return this.pk;
    }

    public void setPk(Long pk) {
        this.pk = pk;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    protected ReaderDetailsSQLDataModel() {
        // for ORM only
    }
}
