package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import pt.psoft.g1.psoftg1.shared.model.StringUtilsCustom;

@Getter
@Embeddable
public class NameSQLDataModel {

    @NotNull
    @NotBlank
    @Column(name="NAME", length = 150)
    String name;

    public NameSQLDataModel(String name){
        setName(name);
    }

    public void setName(String name){
        if(name == null)
            throw new IllegalArgumentException("Name cannot be null");
        if(name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank, nor only white spaces");
        if(!StringUtilsCustom.isAlphanumeric(name))
            throw new IllegalArgumentException("Name can only contain alphanumeric characters");
        this.name = name;
    }

    public String toString() {
        return this.name;
    }

    protected NameSQLDataModel() {
        // for ORM only
    }
}


