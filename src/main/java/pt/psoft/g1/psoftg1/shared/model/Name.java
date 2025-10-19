package pt.psoft.g1.psoftg1.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import org.springframework.context.annotation.PropertySource;

@Getter
@Embeddable
@PropertySource({"classpath:config/library.properties"})
public class Name {
    @NotNull
    @NotBlank
    @Column(name="NAME", length = 150)
    String name;
    public Name(String name){
        setName(name);
    }

    public void setName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        // Accept any printable characters; only enforce length to avoid DB issues
        if (trimmed.length() > 150) {
            throw new IllegalArgumentException("Name is too long");
        }
        this.name = trimmed;
    }
    public String toString() {
        return this.name;
    }

    protected Name() {
        // for ORM only
    }
}
