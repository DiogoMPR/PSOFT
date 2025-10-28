package pt.psoft.g1.psoftg1.readermanagement.repositories;

import java.time.LocalDate;

public interface BirthDateDataModel {
    String getPk();
    void setPk(String pk);

    LocalDate getBirthDate();
    void setBirthDate(LocalDate birthDate);
}
