package pt.psoft.g1.psoftg1.shared.infrastructure.mappers.impl;

import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameRedisDataModel;
import pt.psoft.g1.psoftg1.shared.model.Name;

@Component
public class NameRedisMapper {

    public NameRedisDataModel toDataModel(Name name) {
        if (name == null) return null;
        return new NameRedisDataModel(name.toString());
    }

    public Name toDomain(NameRedisDataModel dataModel) {
        if (dataModel == null) return null;
        return new Name(dataModel.toString());
    }
}
