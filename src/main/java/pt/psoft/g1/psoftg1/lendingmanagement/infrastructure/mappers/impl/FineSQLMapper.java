package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.FineDataModelMapper;

import java.lang.reflect.Field;

@Component
@Profile({"jpa", "jpa_redis"})
public class FineSQLMapper implements FineDataModelMapper {

    @Override
    public FineDataModel toDataModel(Fine fine) {
        if (fine == null) return null;
        String pk = null;
        try { pk = (String) fine.getClass().getDeclaredField("pk").get(fine); } catch (Exception ignored) {}
        int fineValue = 0;
        try { Field f = fine.getClass().getDeclaredField("fineValuePerDayInCents"); f.setAccessible(true); fineValue = f.getInt(fine); } catch (Exception ignored){}
        int cents = 0;
        try { Field f = fine.getClass().getDeclaredField("centsValue"); f.setAccessible(true); cents = f.getInt(fine); } catch (Exception ignored){}
        String lendingPk = null;
        String lendingNumber = null;
        try {
            Field lendingField = fine.getClass().getDeclaredField("lending");
            lendingField.setAccessible(true);
            Object lending = lendingField.get(fine);
            if (lending != null) {
                try { lendingPk = (String) lending.getClass().getDeclaredField("pk").get(lending); } catch (Exception ignored) {}
                try { Object ln = lending.getClass().getMethod("getLendingNumber").invoke(lending); if (ln != null) lendingNumber = ln.toString(); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}

        return new FineSQLDataModel(pk, fineValue, cents, lendingPk, lendingNumber);
    }

    @Override
    public Fine toDomain(FineDataModel dataModel) {
        if (dataModel == null) return null;
        // construction of Fine domain requires Lending domain instance -> repository will handle that.
        return null;
    }
}
