package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineDataModel;

@Entity
@Access(AccessType.FIELD)
@Table(name = "fine")
@Getter
@Setter
@NoArgsConstructor
public class FineSQLDataModel implements FineDataModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "pk")
    private Long pk;

    @Column(name = "fine_value_per_day_in_cents", nullable = false)
    private int fineValuePerDayInCents;

    @Column(name = "fine_cents_value", nullable = false)
    private int centsValue;

    @Column(name = "lending_pk")
    private Long lendingPk;

    @Column(name = "lending_number", length = 32)
    private String lendingNumber;

    public FineSQLDataModel(Long pk, int fineValuePerDayInCents, int centsValue, Long lendingPk, String lendingNumber) {
        this.pk = pk;
        this.fineValuePerDayInCents = fineValuePerDayInCents;
        this.centsValue = centsValue;
        this.lendingPk = lendingPk;
        this.lendingNumber = lendingNumber;
    }
}
