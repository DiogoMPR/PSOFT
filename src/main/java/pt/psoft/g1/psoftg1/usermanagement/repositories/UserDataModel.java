package pt.psoft.g1.psoftg1.usermanagement.repositories;

import java.time.LocalDateTime;
import java.util.Set;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameDataModel;

public interface UserDataModel {

    Long getId();
    void setId(Long id);

    Long getVersion();
    void setVersion(Long version);

    String getUsername();
    void setUsername(String username);

    String getPassword();
    void setPassword(String password);

    NameDataModel getName();
    void setName(NameDataModel name);

    Set<String> getRoles();
    void setRoles(Set<String> roles);

    boolean isEnabled();
    void setEnabled(boolean enabled);

    LocalDateTime getCreatedAt();
    void setCreatedAt(LocalDateTime createdAt);

    String getPhotoURI();
    void setPhotoURI(String photoURI);
}
