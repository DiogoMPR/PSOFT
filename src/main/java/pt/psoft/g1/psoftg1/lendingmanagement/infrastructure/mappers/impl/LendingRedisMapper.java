package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingRedisDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModelMapper;

import java.time.LocalDate;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class LendingRedisMapper implements LendingDataModelMapper {

    @Override
    public LendingDataModel toDataModel(Lending lending) {
        if (lending == null) return null;

        // Reuse reflection helpers from SQL mapper logic inline (keeps this file self-contained and simple)
        Long pk = null;
        try { pk = (Long) lending.getClass().getMethod("getPk").invoke(lending); } catch (Exception ignored) {}
        String lendingNumber = null;
        try {
            Object ln = lending.getClass().getMethod("getLendingNumber").invoke(lending);
            lendingNumber = ln != null ? ln.toString() : null;
        } catch (Exception ignored) {}
        LocalDate startDate = null;
        try { startDate = (LocalDate) lending.getClass().getMethod("getStartDate").invoke(lending); } catch (Exception ignored) {}
        LocalDate limitDate = null;
        try { limitDate = (LocalDate) lending.getClass().getMethod("getLimitDate").invoke(lending); } catch (Exception ignored) {}

        LocalDate returnedDate = null;
        try {
            Object ret = lending.getClass().getMethod("getReturnedDate").invoke(lending);
            if (ret instanceof LocalDate) returnedDate = (LocalDate) ret;
            else if (ret instanceof java.util.Optional) returnedDate = (LocalDate) ((java.util.Optional<?>) ret).orElse(null);
        } catch (Exception ignored) {}

        int fineValue = 0;
        try {
            Object fv = lending.getClass().getMethod("getFineValuePerDayInCents").invoke(lending);
            if (fv instanceof Number) fineValue = ((Number) fv).intValue();
        } catch (Exception ignored) {}

        String commentary = null;
        try { commentary = (String) lending.getClass().getMethod("getCommentary").invoke(lending); } catch (Exception ignored) {}

        Long bookPk = null;
        try {
            Object book = lending.getClass().getDeclaredField("book").get(lending);
            if (book != null) {
                try { bookPk = (Long) book.getClass().getMethod("getPk").invoke(book); } catch (Exception ex2) {
                    try { bookPk = (Long) book.getClass().getDeclaredField("pk").get(book); } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        Long readerPk = null;
        try {
            Object reader = lending.getClass().getDeclaredField("readerDetails").get(lending);
            if (reader != null) {
                try { readerPk = (Long) reader.getClass().getMethod("getPk").invoke(reader); } catch (Exception ex2) {
                    try { readerPk = (Long) reader.getClass().getDeclaredField("pk").get(reader); } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        LendingRedisDataModel dm = new LendingRedisDataModel(pk, lendingNumber, startDate, limitDate,
                returnedDate, fineValue, commentary, bookPk, readerPk,
                0L);
        return dm;
    }

    @Override
    public Lending toDomain(LendingDataModel dataModel) {
        return null; // construção do domínio tratada pela implementação relacional / serviços
    }
}
