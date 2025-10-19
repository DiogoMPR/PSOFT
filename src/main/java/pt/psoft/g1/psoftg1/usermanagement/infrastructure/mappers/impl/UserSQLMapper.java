package pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl;

import org.mapstruct.Mapper;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserSQLDataModelFactory;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.LibrarianSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.ReaderSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserSQLDataModel;

@Mapper(componentModel = "spring", uses = UserSQLDataModelFactory.class)
public interface UserSQLMapper
{
    User toModel(UserSQLDataModel entity);
    UserSQLDataModel toEntity(User model);

    Librarian toModel(LibrarianSQLDataModel entity);
    LibrarianSQLDataModel toEntity(Librarian model);

    Reader toModel(ReaderSQLDataModel entity);
    ReaderSQLDataModel toEntity(Reader model);

    default String map(NameDataModel value)
    {
        return value == null ? null : value.toString();
    }
}