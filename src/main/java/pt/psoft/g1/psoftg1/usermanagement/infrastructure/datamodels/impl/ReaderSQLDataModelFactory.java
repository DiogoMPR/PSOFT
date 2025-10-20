package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import org.mapstruct.ObjectFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"jpa", "jpa_redis"})
public class ReaderSQLDataModelFactory {
    @ObjectFactory
    public ReaderSQLDataModel create() {
        return new ReaderSQLDataModel();
    }
}
