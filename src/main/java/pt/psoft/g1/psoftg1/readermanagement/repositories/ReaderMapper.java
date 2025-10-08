package pt.psoft.g1.psoftg1.readermanagement.repositories;

import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

public interface ReaderMapper {
    ReaderDataModel toDataModel(ReaderDetails readerDetails);
    ReaderDetails toDomain(ReaderDataModel dataModel);
}