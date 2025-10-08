package pt.psoft.g1.psoftg1.lendingmanagement.repositories;

import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;

public interface LendingMapper {
    LendingDataModel toDataModel(Lending lending);
    Lending toDomain(LendingDataModel dataModel);
}