package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameSQLDataModel;
import pt.psoft.g1.psoftg1.shared.model.Name;

@Component
public class NameSQLMapper {

    public NameSQLDataModel toDataModel(Name name) {
        if (name == null) return null;
        return new NameSQLDataModel(name.toString());
    }

    public Name toDomain(NameSQLDataModel dataModel) {
        if (dataModel == null) return null;
        return new Name(dataModel.toString());
    }
}
