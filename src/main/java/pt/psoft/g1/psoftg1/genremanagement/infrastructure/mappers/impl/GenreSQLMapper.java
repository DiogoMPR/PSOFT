package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

@Component
@Profile({"jpa", "jpa_redis"})
public class GenreSQLMapper {

    public Genre toDomain(GenreSQLDataModel dm) {
        if (dm == null) return null;
        Genre g = new Genre(dm.getGenre());
        try { g.setPk(dm.getPk()); } catch (Exception ignored) {}
        return g;
    }

    public GenreSQLDataModel toDataModel(Genre model) {
        if (model == null) return null;
        String pk = model.getPk();
        if (pk != null) {
            return new GenreSQLDataModel(pk, model.getGenre());
        } else {
            return new GenreSQLDataModel(model.getGenre());
        }
    }
}
