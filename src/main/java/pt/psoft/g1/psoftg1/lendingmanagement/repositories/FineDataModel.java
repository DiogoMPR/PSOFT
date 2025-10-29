package pt.psoft.g1.psoftg1.lendingmanagement.repositories;

public interface FineDataModel {
    String getPk();
    void setPk(String pk);

    int getFineValuePerDayInCents();
    void setFineValuePerDayInCents(int v);

    int getCentsValue();
    void setCentsValue(int v);

    String getLendingPk();
    void setLendingPk(String pk);

    String getLendingNumber();
    void setLendingNumber(String ln);
}
