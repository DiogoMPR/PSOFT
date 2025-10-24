package pt.psoft.g1.psoftg1.lendingmanagement.repositories;

import pt.psoft.g1.psoftg1.lendingmanagement.model.Fine;

public interface FineDataModelMapper {
    FineDataModel toDataModel(Fine fine);
    Fine toDomain(FineDataModel dataModel);
}
