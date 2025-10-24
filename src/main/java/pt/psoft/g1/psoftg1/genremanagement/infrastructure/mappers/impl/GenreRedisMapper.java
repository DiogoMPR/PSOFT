package pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreRedisDataModel;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class GenreRedisMapper {

    public Genre toDomain(GenreRedisDataModel dm) {
        if (dm == null) return null;
        Genre g = new Genre(dm.getGenre());
        try { g.setPk(dm.getPk()); } catch (Exception ignored) {}
        return g;
    }

    public GenreRedisDataModel toDataModel(Genre model) {
        if (model == null) return null;
        return new GenreRedisDataModel(model.getPk(), model.getGenre());
    }
}
