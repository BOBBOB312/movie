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

        save("Inception", 2010, "Sci-Fi", "Christopher Nolan",
                "Leonardo DiCaprio, Joseph Gordon-Levitt, Elliot Page",
                "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
                "https://picsum.photos/seed/inception/400/560");

        save("Interstellar", 2014, "Sci-Fi", "Christopher Nolan",
                "Matthew McConaughey, Anne Hathaway, Jessica Chastain",
                "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
                "https://picsum.photos/seed/interstellar/400/560");

        save("The Shawshank Redemption", 1994, "Drama", "Frank Darabont",
                "Tim Robbins, Morgan Freeman",
                "Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.",
                "https://picsum.photos/seed/shawshank/400/560");

        save("The Dark Knight", 2008, "Action", "Christopher Nolan",
                "Christian Bale, Heath Ledger, Aaron Eckhart",
                "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.",
                "https://picsum.photos/seed/darkknight/400/560");

        save("Pulp Fiction", 1994, "Crime", "Quentin Tarantino",
                "John Travolta, Uma Thurman, Samuel L. Jackson",
                "The lives of two mob hitmen, a boxer, a gangster and his wife, and a pair of diner bandits intertwine in four tales of violence and redemption.",
                "https://picsum.photos/seed/pulpfiction/400/560");

        save("The Matrix", 1999, "Sci-Fi", "Lana Wachowski, Lilly Wachowski",
                "Keanu Reeves, Laurence Fishburne, Carrie-Anne Moss",
                "A computer hacker learns from mysterious rebels about the true nature of his reality and his role in the war against its controllers.",
                "https://picsum.photos/seed/matrix/400/560");

        save("Parasite", 2019, "Thriller", "Bong Joon-ho",
                "Song Kang-ho, Lee Sun-kyun, Cho Yeo-jeong",
                "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan.",
                "https://picsum.photos/seed/parasite/400/560");

        save("Spirited Away", 2001, "Animation", "Hayao Miyazaki",
                "Rumi Hiiragi, Miyu Irino, Mari Natsuki",
                "During her family's move to the suburbs, a sullen 10-year-old girl wanders into a world ruled by gods, witches, and spirits.",
                "https://picsum.photos/seed/spiritedaway/400/560");

        save("Your Name", 2016, "Animation", "Makoto Shinkai",
                "Ryunosuke Kamiki, Mone Kamishiraishi",
                "Two strangers find themselves linked in a bizarre way. When a connection forms, will distance be the only thing to keep them apart?",
                "https://picsum.photos/seed/yourname/400/560");

        save("Farewell My Concubine", 1993, "Drama", "Chen Kaige",
                "Leslie Cheung, Fengyi Zhang, Gong Li",
                "Two boys meet at an opera training school in Beijing. Their friendship endures through decades of personal and political upheaval.",
                "https://picsum.photos/seed/concubine/400/560");
    }

    private void save(String title, int year, String genre, String director,
                      String actors, String description, String posterUrl) {
        MovieEntity m = new MovieEntity();
        m.setTitle(title);
        m.setReleaseYear(year);
        m.setGenre(genre);
        m.setDirector(director);
        m.setActors(actors);
        m.setDescription(description);
        m.setPosterUrl(posterUrl);
        movieRepository.save(m);
    }
}
