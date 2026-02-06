package com.movie.movie.config;

import com.movie.movie.model.MovieEntity;
import com.movie.movie.repo.MovieRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {
    private final MovieRepository movieRepository;

    public DataInitializer(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @PostConstruct
    public void init() {
        if (movieRepository.count() > 0) {
            return;
        }
        MovieEntity m1 = new MovieEntity();
        m1.setTitle("Inception");
        m1.setReleaseYear(2010);
        m1.setGenre("Sci-Fi");
        m1.setDirector("Christopher Nolan");
        m1.setActors("Leonardo DiCaprio, Joseph Gordon-Levitt");
        m1.setDescription("A thief who steals corporate secrets through dream-sharing technology.");
        m1.setPosterUrl("https://picsum.photos/seed/inception/400/560");
        movieRepository.save(m1);

        MovieEntity m2 = new MovieEntity();
        m2.setTitle("Interstellar");
        m2.setReleaseYear(2014);
        m2.setGenre("Sci-Fi");
        m2.setDirector("Christopher Nolan");
        m2.setActors("Matthew McConaughey, Anne Hathaway");
        m2.setDescription("A team travels through a wormhole in space in an attempt to ensure humanity's survival.");
        m2.setPosterUrl("https://picsum.photos/seed/interstellar/400/560");
        movieRepository.save(m2);
    }
}
