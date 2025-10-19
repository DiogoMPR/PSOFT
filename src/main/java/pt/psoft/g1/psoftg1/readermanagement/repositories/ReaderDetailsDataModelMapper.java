package pt.psoft.g1.psoftg1.readermanagement.repositories;

import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

public interface ReaderDetailsDataModelMapper {
    ReaderDetailsSQLDataModel toDataModel(ReaderDetails readerDetails);
    ReaderDetails toDomain(ReaderDetailsSQLDataModel dataModel);
}
