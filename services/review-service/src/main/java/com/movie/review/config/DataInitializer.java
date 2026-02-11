package com.movie.review.config;

import com.movie.review.model.CommentDoc;
import com.movie.review.model.ReviewDoc;
import com.movie.review.repo.CommentRepository;
import com.movie.review.repo.ReviewRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer {
    private final ReviewRepository reviewRepository;
    private final CommentRepository commentRepository;

    public DataInitializer(ReviewRepository reviewRepository, CommentRepository commentRepository) {
        this.reviewRepository = reviewRepository;
        this.commentRepository = commentRepository;
    }

    @PostConstruct
    public void init() {
        if (reviewRepository.count() > 0) {
            return;
        }

        // Reviews for movie 1 (Inception)
        ReviewDoc r1 = createReview(1L, 2L, "alice", "Mind-bending masterpiece",
                "Nolan delivers a visually stunning and intellectually challenging film. The layered dream sequences are brilliantly executed, and DiCaprio gives a powerful performance. A must-watch for sci-fi fans.",
                List.of("sci-fi", "thriller", "masterpiece"), false, "APPROVED", 12L);
        reviewRepository.save(r1);

        ReviewDoc r2 = createReview(1L, 3L, "bob", "Great but confusing",
                "The visual effects are incredible and the concept is original. However, the plot can be hard to follow at times. I had to watch it twice to fully understand the ending.",
                List.of("sci-fi", "complex"), false, "APPROVED", 5L);
        reviewRepository.save(r2);

        // Reviews for movie 2 (Interstellar)
        ReviewDoc r3 = createReview(2L, 2L, "alice", "An emotional space odyssey",
                "Interstellar combines hard science with deep emotion. The relationship between Cooper and Murph is the heart of the film. Hans Zimmer's score is unforgettable.",
                List.of("sci-fi", "emotional", "space"), false, "APPROVED", 18L);
        reviewRepository.save(r3);

        // Reviews for movie 3 (The Shawshank Redemption)
        ReviewDoc r4 = createReview(3L, 4L, "charlie", "The greatest film ever made",
                "A timeless story about hope and perseverance. Morgan Freeman's narration is iconic, and the ending is one of the most satisfying in cinema history.",
                List.of("drama", "classic", "masterpiece"), false, "APPROVED", 25L);
        reviewRepository.save(r4);

        // Reviews for movie 4 (The Dark Knight)
        ReviewDoc r5 = createReview(4L, 3L, "bob", "Heath Ledger's Joker is legendary",
                "This film transcends the superhero genre. Heath Ledger's performance as the Joker is haunting and unforgettable. The interrogation scene alone is worth the price of admission.",
                List.of("action", "superhero", "masterpiece"), false, "APPROVED", 30L);
        reviewRepository.save(r5);

        ReviewDoc r6 = createReview(4L, 5L, "diana", "Dark, intense, and brilliant",
                "Nolan crafted a crime thriller that happens to feature Batman. The moral dilemmas presented are thought-provoking, and the action sequences are top-notch.",
                List.of("action", "thriller"), false, "APPROVED", 8L);
        reviewRepository.save(r6);

        // Reviews for movie 7 (Parasite)
        ReviewDoc r7 = createReview(7L, 4L, "charlie", "A genre-defying masterwork",
                "Bong Joon-ho masterfully blends dark comedy, thriller, and social commentary. Every scene is meticulously crafted. The twist halfway through completely changes the film.",
                List.of("thriller", "social-commentary"), true, "APPROVED", 15L);
        reviewRepository.save(r7);

        // A pending review
        ReviewDoc r8 = createReview(8L, 5L, "diana", "Miyazaki's finest work",
                "Spirited Away is a magical journey that appeals to all ages. The animation is breathtaking and the story is deeply moving.",
                List.of("animation", "fantasy"), false, "PENDING", 0L);
        reviewRepository.save(r8);

        // Comments on reviews
        CommentDoc c1 = createComment(r1.getReviewId(), 3L, "bob", "Totally agree! The spinning top ending still haunts me.");
        commentRepository.save(c1);

        CommentDoc c2 = createComment(r1.getReviewId(), 4L, "charlie", "I think the ending is intentionally ambiguous. Nolan is a genius.");
        commentRepository.save(c2);

        CommentDoc c3 = createComment(r4.getReviewId(), 2L, "alice", "Couldn't agree more. This film gives me hope every time I watch it.");
        commentRepository.save(c3);

        CommentDoc c4 = createComment(r5.getReviewId(), 5L, "diana", "RIP Heath Ledger. His Joker will never be surpassed.");
        commentRepository.save(c4);

        CommentDoc c5 = createComment(r5.getReviewId(), 2L, "alice", "The pencil trick scene is absolutely chilling.");
        commentRepository.save(c5);
    }

    private ReviewDoc createReview(Long movieId, Long userId, String username, String title,
                                   String content, List<String> tags, boolean spoiler,
                                   String status, Long likeCount) {
        ReviewDoc r = new ReviewDoc();
        r.setMovieId(movieId);
        r.setUserId(userId);
        r.setUsername(username);
        r.setTitle(title);
        r.setContent(content);
        r.setTags(tags);
        r.setSpoiler(spoiler);
        r.setStatus(status);
        r.setLikeCount(likeCount);
        return r;
    }

    private CommentDoc createComment(String reviewId, Long userId, String username, String content) {
        CommentDoc c = new CommentDoc();
        c.setReviewId(reviewId);
        c.setUserId(userId);
        c.setUsername(username);
        c.setContent(content);
        return c;
    }
}
