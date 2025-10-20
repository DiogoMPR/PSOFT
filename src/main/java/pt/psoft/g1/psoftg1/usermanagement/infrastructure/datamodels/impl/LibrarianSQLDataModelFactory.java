package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import org.mapstruct.ObjectFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"jpa", "jpa_redis"})
public class LibrarianSQLDataModelFactory {
    @ObjectFactory
    public LibrarianSQLDataModel create() {
        return new LibrarianSQLDataModel();
    }
}
