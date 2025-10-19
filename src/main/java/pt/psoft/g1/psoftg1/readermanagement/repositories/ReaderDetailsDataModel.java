package pt.psoft.g1.psoftg1.readermanagement.repositories;

import java.time.LocalDate;
import java.util.List;

public interface ReaderDetailsDataModel {
    Long getPk();
    void setPk(Long pk);

    Long getReaderPk();
    void setReaderPk(Long readerPk);

    String getReaderNumber();           
    void setReaderNumber(String readerNumber);

    LocalDate getBirthDate();
    void setBirthDate(LocalDate birthDate);

    String getPhoneNumber();
    void setPhoneNumber(String phoneNumber);

    boolean isGdprConsent();
    void setGdprConsent(boolean gdpr);

    boolean isMarketingConsent();
    void setMarketingConsent(boolean marketing);

    boolean isThirdPartySharingConsent();
    void setThirdPartySharingConsent(boolean thirdParty);

    Long getVersion();
    void setVersion(Long version);

    List<Long> getInterestList();        // list of genre PKs
    void setInterestList(List<Long> interestList);
}
