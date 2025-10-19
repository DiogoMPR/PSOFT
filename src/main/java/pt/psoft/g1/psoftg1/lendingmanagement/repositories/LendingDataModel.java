package pt.psoft.g1.psoftg1.lendingmanagement.repositories;

import java.time.LocalDate;

public interface LendingDataModel {
    Long getPk();
    void setPk(Long pk);

    long getVersion();
    void setVersion(long version);

    String getLendingNumber();
    void setLendingNumber(String lendingNumber);

    LocalDate getStartDate();
    void setStartDate(LocalDate d);

    LocalDate getLimitDate();
    void setLimitDate(LocalDate d);

    LocalDate getReturnedDate();
    void setReturnedDate(LocalDate d);

    int getFineValuePerDayInCents();
    void setFineValuePerDayInCents(int v);

    String getCommentary();
    void setCommentary(String c);

    Long getBookPk();
    void setBookPk(Long bookPk);

    Long getReaderPk();
    void setReaderPk(Long readerPk);
}