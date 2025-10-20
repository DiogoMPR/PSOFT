package pt.psoft.g1.psoftg1.usermanagement.repositories;

import pt.psoft.g1.psoftg1.usermanagement.model.User;

public interface UserMapper {

    User toDomain(UserDataModel dataModel);

    UserDataModel toDataModel(User user);
}
