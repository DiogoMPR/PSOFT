package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModel;

import java.time.LocalDate;

@Entity
@Table(name = "lending")
@Getter
@Setter
@NoArgsConstructor
public class LendingSQLDataModel implements LendingDataModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "pk")
    private Long pk;

    @Version
    private long version;

    // store LendingNumber as string
    @Column(name = "lending_number", unique = true, nullable = false, length = 32)
    private String lendingNumber;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "limit_date", nullable = false)
    private LocalDate limitDate;

    @Column(name = "returned_date")
    private LocalDate returnedDate;

    @Column(name = "fine_value_per_day_in_cents", nullable = false)
    private int fineValuePerDayInCents;

    @Column(name = "commentary", length = 1024)
    private String commentary;

    // FK stored as plain longs to decouple from other modules' DataModels/entities
    @Column(name = "book_pk")
    private Long bookPk;

    @Column(name = "reader_pk")
    private Long readerPk;

    public LendingSQLDataModel(Long pk, String lendingNumber, LocalDate startDate, LocalDate limitDate,
                               LocalDate returnedDate, int fineValuePerDayInCents, String commentary,
                               Long bookPk, Long readerPk, long version) {
        this.pk = pk;
        this.lendingNumber = lendingNumber;
        this.startDate = startDate;
        this.limitDate = limitDate;
        this.returnedDate = returnedDate;
        this.fineValuePerDayInCents = fineValuePerDayInCents;
        this.commentary = commentary;
        this.bookPk = bookPk;
        this.readerPk = readerPk;
        this.version = version;
    }
}
