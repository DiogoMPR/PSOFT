package pt.psoft.g1.psoftg1.lendingmanagement.repositories;

public interface LendingDataModel {
    Long getPk();
    String getLendingNumber();
    String getBookIsbn();
    String getReaderNumber();
    java.time.LocalDate getStartDate();
    java.time.LocalDate getLimitDate();
    java.time.LocalDate getReturnedDate();
    Long getVersion();
    void setPk(Long pk);
    void setLendingNumber(String lendingNumber);
    void setBookIsbn(String bookIsbn);
    void setReaderNumber(String readerNumber);
    void setStartDate(java.time.LocalDate startDate);
    void setLimitDate(java.time.LocalDate limitDate);
    void setReturnedDate(java.time.LocalDate returnedDate);
    void setVersion(Long version);
}