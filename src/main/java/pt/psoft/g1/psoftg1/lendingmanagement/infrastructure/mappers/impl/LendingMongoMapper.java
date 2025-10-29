package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.springframework.data.mapping.MappingException;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingMongoDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;

/**
 * The {@code LendingMongoMapper} class is responsible for mapping between
 * the domain-level {@link Lending} entity and its MongoDB persistence model
 * {@link LendingMongoDataModel}.
 *
 * <p>It provides conversion methods in both directions:
 * <ul>
 *     <li>{@link #toDataModel(Lending)} — converts a domain entity into a MongoDB document representation.</li>
 *     <li>{@link #toDomainModel(LendingMongoDataModel)} — reconstructs a domain entity from a MongoDB document.</li>
 * </ul>
 *
 * <p>This mapper isolates the persistence layer from the business logic layer,
 * enabling flexibility for switching database technologies without impacting domain code.
 */
@Component
public class LendingMongoMapper {

    /**
     * Converts a domain {@link Lending} object into a {@link LendingMongoDataModel}
     * for persistence in MongoDB.
     *
     * @param lending the domain entity to be converted
     * @return the MongoDB data model representation
     * @throws MappingException if the provided domain object is null or invalid
     */
    public LendingMongoDataModel toDataModel(Lending lending) {
        if (lending == null) {
            throw new MappingException("Cannot map null Lending to LendingMongoDataModel");
        }

        try {
            LendingMongoDataModel dataModel = new LendingMongoDataModel();
            dataModel.setId(lending.getLendingNumber());
            dataModel.setLendingNumber(lending.getLendingNumber());
            dataModel.setBook(lending.getBook());
            dataModel.setReaderDetails(lending.getReaderDetails());
            dataModel.setStartDate(lending.getStartDate());
            dataModel.setLimitDate(lending.getLimitDate());
            dataModel.setReturnedDate(lending.getReturnedDate());
            dataModel.setFineValuePerDayInCents(lending.getFineValuePerDayInCents());
            return dataModel;

        } catch (Exception e) {
            throw new MappingException("Error mapping Lending to LendingMongoDataModel", e);
        }
    }

    /**
     * Converts a MongoDB {@link LendingMongoDataModel} document into a domain {@link Lending} entity.
     *
     * @param dataModel the MongoDB data model to be converted
     * @return the corresponding domain entity
     * @throws MappingException if the provided data model is null or has invalid data
     */
    public Lending toDomainModel(LendingMongoDataModel dataModel) {
        if (dataModel == null) {
            throw new MappingException("Cannot map null LendingMongoDataModel to Lending");
        }

        try {
            String lendingNumber = dataModel.getLendingNumber();
            if (lendingNumber == null || !lendingNumber.contains("/")) {
                throw new MappingException("Invalid lendingNumber format in Mongo data: " + lendingNumber);
            }

            String[] parts = lendingNumber.split("/");
            int year = Integer.parseInt(parts[0]);
            int seq = Integer.parseInt(parts[1]);
            int duration = (int) java.time.temporal.ChronoUnit.DAYS.between(
                    dataModel.getStartDate(), dataModel.getLimitDate()
            );

            return Lending.newBootstrappingLending(
                    dataModel.getBook(),
                    dataModel.getReaderDetails(),
                    year,
                    seq,
                    dataModel.getStartDate(),
                    dataModel.getReturnedDate(),
                    duration,
                    dataModel.getFineValuePerDayInCents()
            );

        } catch (Exception e) {
            throw new MappingException("Error mapping LendingMongoDataModel to Lending", e);
        }
    }
}
