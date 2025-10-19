package pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.EntityWithPhotoDataModel;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.PhotoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.ReaderSQLDataModel;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Entity
@Table(name = "READER_DETAILS")
@Profile("jpa")
@Primary
@Getter
@Setter
public class ReaderDetailsSQLDataModel extends EntityWithPhotoDataModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long pk;

    @OneToOne
    private ReaderSQLDataModel reader;

    @Embedded
    private ReaderNumberSQLDataModel readerNumber;

    @Embedded
    private BirthDateSQLDataModel birthDate;

    @Embedded
    private PhoneNumberSQLDataModel phoneNumber;

    @Basic
    private boolean gdprConsent;

    @Basic
    private boolean marketingConsent;

    @Basic
    private boolean thirdPartySharingConsent;

    @Version
    private Long version;

    @ManyToMany
    private List<GenreSQLDataModel> interestList;

    protected ReaderDetailsSQLDataModel() {}

    public ReaderDetailsSQLDataModel(ReaderNumberSQLDataModel readerNumber, ReaderSQLDataModel reader, BirthDateSQLDataModel birthDate,
                                     PhoneNumberSQLDataModel phoneNumber, boolean gdpr, boolean marketing, boolean thirdParty,
                                     PhotoDataModel photoURI, List<GenreSQLDataModel> interestList)
    {
        setReaderNumber(readerNumber);
        setReader(reader);
        setBirthDate(birthDate);
        setPhoneNumber(phoneNumber);
        setGdprConsent(gdpr);
        setMarketingConsent(marketing);
        setThirdPartySharingConsent(thirdParty);
        setPhoto(photoURI);
        setInterestList(interestList);
    }
}
