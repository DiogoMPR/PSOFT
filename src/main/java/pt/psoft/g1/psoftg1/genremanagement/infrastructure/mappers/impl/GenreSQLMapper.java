package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

@Component
public class GenreSQLMapper {

    public Genre toModel(GenreSQLDataModel dm) {
        if (dm == null) return null;
        Genre g = new Genre(dm.getGenre());
        // domain has setPk method in your current domain implementation
        try {
            g.setPk(dm.getPk());
        } catch (Exception ignored) {}
        return g;
    }

    public GenreSQLDataModel toDataModel(Genre model) {
        if (model == null) return null;
        GenreSQLDataModel dm = new GenreSQLDataModel(model.getGenre());
        Long pk = model.getPk();
        if (pk != null) {
            dm.setPk(pk);
        }
        return dm;
    }
}
