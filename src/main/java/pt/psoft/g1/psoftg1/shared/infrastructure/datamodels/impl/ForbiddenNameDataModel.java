package pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "forbidden_names")
@NoArgsConstructor
@Profile("jpa")
@Primary
public class ForbiddenNameDataModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pk;

    @Getter
    @Setter
    @Column(nullable = false)
    @Size(min = 1)
    private String forbiddenName;

    public ForbiddenNameDataModel(String forbiddenName)
    {
        setForbiddenName(forbiddenName);
    }
}
