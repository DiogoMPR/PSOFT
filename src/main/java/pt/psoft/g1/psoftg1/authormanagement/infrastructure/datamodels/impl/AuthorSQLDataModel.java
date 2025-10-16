package pt.psoft.g1.psoftg1.authormanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pt.psoft.g1.psoftg1.authormanagement.repositories.AuthorDataModel;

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

    @Column(name = "NAME", nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 4096)
    private String bio;

    @Column
    private String photoURI;

    protected AuthorSQLDataModel() {}

    public AuthorSQLDataModel(Long authorNumber, String name, String bio, String photoURI, long version) {
        this.authorNumber = authorNumber;
        this.name = name;
        this.bio = bio;
        this.photoURI = photoURI;
        this.version = version;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getBio() {
        return this.bio;
    }

    @Override
    public void setBio(String bio) {
        this.bio = bio;
    }
}
