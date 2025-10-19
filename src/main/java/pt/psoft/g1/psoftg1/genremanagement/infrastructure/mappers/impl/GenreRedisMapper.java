package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

@Component
public class GenreRedisMapper {

    public Genre toModel(GenreRedisDataModel dm) {
        if (dm == null) return null;
        Genre g = new Genre(dm.getGenre());
        try { g.setPk(dm.getPk()); } catch (Exception ignored) {}
        return g;
    }

    public GenreRedisDataModel toDataModel(Genre model) {
        if (model == null) return null;
        GenreRedisDataModel dm = new GenreRedisDataModel(model.getPk(), model.getGenre());
        return dm;
    }
}
