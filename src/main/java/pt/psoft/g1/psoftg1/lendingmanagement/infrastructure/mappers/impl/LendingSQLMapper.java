package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl.ReaderDetailsSQLMapper;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.datamodels.impl.BookSQLDataModel;
import pt.psoft.g1.psoftg1.bookmanagement.infrastructure.mappers.impl.BookSQLMapper;

@Component
@Profile({"jpa", "jpa_redis"})
public class LendingSQLMapper {

    private final BookSQLMapper bookMapper;
    private final ReaderDetailsSQLMapper readerMapper;
    private final EntityManager entityManager;

    @Autowired
    public LendingSQLMapper(BookSQLMapper bookMapper, ReaderDetailsSQLMapper readerMapper, EntityManager entityManager) {
        this.bookMapper = bookMapper;
        this.readerMapper = readerMapper;
        this.entityManager = entityManager;
    }

    public LendingSQLDataModel toDataModel(Lending lending) {
        // Garante que usas o BookSQLDataModel managed pelo JPA
        String bookPk = lending.getBook().getPk();
        BookSQLDataModel bookEntity = entityManager.getReference(BookSQLDataModel.class, bookPk);

        LendingSQLDataModel dataModel = new LendingSQLDataModel(
                bookEntity,
                readerMapper.toDataModel(lending.getReaderDetails()),
                extractSeqFromLendingNumber(lending.getLendingNumber()),
                (int) java.time.temporal.ChronoUnit.DAYS.between(lending.getStartDate(), lending.getLimitDate()),
                lending.getFineValuePerDayInCents()
        );
        setCommonFieldsFromDomain(dataModel, lending);
        return dataModel;
    }

    public Lending toDomain(LendingSQLDataModel dataModel) {
        Lending lending = new Lending(
                bookMapper.toDomain(dataModel.getBook()),
                readerMapper.toDomain(dataModel.getReaderDetails()),
                extractSeqFromLendingNumber(dataModel.getLendingNumber()),
                (int) java.time.temporal.ChronoUnit.DAYS.between(dataModel.getStartDate(), dataModel.getLimitDate()),
                dataModel.getFineValuePerDayInCents()
        );
        setCommonFieldsFromDataModel(lending, dataModel);
        return lending;
    }

    // Métodos auxiliares privados

    private void setCommonFieldsFromDomain(LendingSQLDataModel dataModel, Lending lending) {
        // pk, version, commentary, returnedDate, lendingNumber
        setField(dataModel, "pk", lending, "pk");
        setField(dataModel, "version", lending, "version");
        setField(dataModel, "commentary", lending, "commentary");
        setField(dataModel, "returnedDate", lending, "returnedDate");
        setField(dataModel, "lendingNumber", lending, "lendingNumber");
    }

    private void setCommonFieldsFromDataModel(Lending lending, LendingSQLDataModel dataModel) {
        setField(lending, "pk", dataModel, "pk");
        setField(lending, "version", dataModel, "version");
        setField(lending, "commentary", dataModel, "commentary");
        setField(lending, "returnedDate", dataModel, "returnedDate");
        setField(lending, "lendingNumber", dataModel, "lendingNumber");
    }

    private int extractSeqFromLendingNumber(String lendingNumber) {
        // Ex: "2024/23" -> 23
        return Integer.parseInt(lendingNumber.split("/")[1]);
    }

    private void setField(Object target, String targetField, Object source, String sourceField) {
        try {
            var tf = target.getClass().getDeclaredField(targetField);
            var sf = source.getClass().getDeclaredField(sourceField);
            tf.setAccessible(true);
            sf.setAccessible(true);
            tf.set(target, sf.get(source));
        } catch (Exception ignored) {}
    }
}
