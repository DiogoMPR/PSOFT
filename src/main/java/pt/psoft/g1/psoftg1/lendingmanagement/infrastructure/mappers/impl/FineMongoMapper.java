package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.FineMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Mapper responsible for converting between
 * {@link FineMongoDataModel} (MongoDB representation)
 * and {@link Fine} (domain model).
 * <p>
 * This ensures clean separation between persistence and domain layers,
 * enabling bidirectional transformations.
 * </p>
 *
 * <p>Spring automatically detects and injects this component where required.</p>
 */
@Component
public class FineMongoMapper {

    /**
     * Converts a domain {@link Fine} object into a {@link FineMongoDataModel}
     * for persistence in MongoDB.
     *
     * @param fine the {@link Fine} domain object
     * @return a corresponding {@link FineMongoDataModel} for MongoDB
     */
    public FineMongoDataModel toDataModel(Fine fine) {
        if (fine == null) return null;

        String lendingId = null;
        if (fine.getLending() != null && fine.getLending().getLendingNumber() != null) {
            lendingId = fine.getLending().getLendingNumber();
        }

        return new FineMongoDataModel(
                fine.getFineValuePerDayInCents(),
                fine.getCentsValue(),
                lendingId
        );
    }

    /**
     * Converts a {@link FineMongoDataModel} document from MongoDB into a domain {@link Fine}.
     *
     * @param dataModel the {@link FineMongoDataModel} document
     * @param lending   the {@link Lending} associated with the fine
     * @return a reconstructed {@link Fine} domain entity
     */
    public Fine toDomain(FineMongoDataModel dataModel, Lending lending) {
        if (dataModel == null) return null;

        try {
            Constructor<Fine> constructor = Fine.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            Fine fine = constructor.newInstance();

            setPrivateField(fine, "centsValue", getPrivateField(dataModel, "centsValue"));
            setPrivateField(fine, "fineValuePerDayInCents", getPrivateField(dataModel, "fineValuePerDayInCents"));

            Object id = getPrivateField(dataModel, "id");
            if (id != null) {
                try {
                    setPrivateField(fine, "pk", Long.parseLong(id.toString()));
                } catch (NumberFormatException ignored) {}
            }

            fine.setLending(lending);
            return fine;

        } catch (Exception e) {
            throw new RuntimeException("Error mapping FineMongoDataModel to Fine", e);
        }
    }

    /**
     * Helper method to set a private field value using reflection.
     */
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        if (value instanceof Number && field.getType() == int.class) {
            field.setInt(target, ((Number) value).intValue());
        } else if (value != null) {
            field.set(target, value);
        }
    }

    /**
     * Helper method to get a private field value using reflection.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
