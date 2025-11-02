package pt.psoft.g1.psoftg1.shared.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.nio.file.Path;

@Getter
@Setter
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pk;

    private String photoFile;

    protected Photo (){}

    public Photo (Path photoPath){
        setPhotoFile(photoPath.toString());
    }
}