package pt.psoft.g1.psoftg1.lendingmanagement.repositories;

public interface FineDataModel {
    Long getPk();
    void setPk(Long pk);

    int getFineValuePerDayInCents();
    void setFineValuePerDayInCents(int v);

    int getCentsValue();
    void setCentsValue(int v);

    Long getLendingPk();
    void setLendingPk(Long pk);

    String getLendingNumber();
    void setLendingNumber(String ln);
}
