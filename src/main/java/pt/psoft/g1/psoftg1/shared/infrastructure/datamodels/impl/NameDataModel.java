package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class NameDataModel {

    @Column(name = "NAME", length = 150)
    @NotNull
    @NotBlank
    private String name;

    public NameDataModel(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}


