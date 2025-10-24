package pt.psoft.g1.psoftg1.readermanagement.repositories;

import java.time.LocalDate;

public interface BirthDateDataModel {
    Long getPk();
    void setPk(Long pk);

    LocalDate getBirthDate();
    void setBirthDate(LocalDate birthDate);
}
