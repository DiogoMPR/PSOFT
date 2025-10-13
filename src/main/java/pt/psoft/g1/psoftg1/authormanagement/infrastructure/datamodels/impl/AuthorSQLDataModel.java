package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;
import pt.psoft.g1.psoftg1.shared.model.Name;
import pt.psoft.g1.psoftg1.authormanagement.model.Bio;


@Entity
@Table(name = "author")
@Getter
@Setter
public class AuthorSQLDataModel implements AuthorDataModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "AUTHOR_NUMBER")
    private Long authorNumber;

    @Version
    private long version;

    @Embedded
    private Name name;

    @Embedded
    private Bio bio;

    @Column
    private String photoURI;

    protected AuthorSQLDataModel() {}

    public AuthorSQLDataModel(Long authorNumber, String name, String bio, String photoURI, long version) {
        this.authorNumber = authorNumber;
        this.name = new Name(name);
        this.bio = new Bio(bio);
        this.photoURI = photoURI;
        this.version = version;
    }

    @Override
    public String getName() {
        return this.name != null ? this.name.toString() : null;
    }

    @Override
    public void setName(String name) {
        this.name = new Name(name);
    }

    @Override
    public String getBio() {
        return this.bio != null ? this.bio.toString() : null;
    }

    @Override
    public void setBio(String bio) {
        this.bio = new Bio(bio);
    }
}
