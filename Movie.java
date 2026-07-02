import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a recommendable item (movie).
 * Genres are used for content-based filtering.
 */
public class Movie {

    private final int id;
    private final String title;
    private final Set<String> genres;
    private final int year;

    public Movie(int id, String title, int year, String... genres) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.genres = new HashSet<>(Arrays.asList(genres));
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public Set<String> getGenres() {
        return genres;
    }

    /**
     * Jaccard similarity between this movie's genres and another's.
     * Used for content-based filtering ("movies like this one").
     */
    public double genreSimilarity(Movie other) {
        Set<String> union = new HashSet<>(this.genres);
        union.addAll(other.genres);
        if (union.isEmpty()) return 0;

        Set<String> intersection = new HashSet<>(this.genres);
        intersection.retainAll(other.genres);

        return (double) intersection.size() / union.size();
    }

    @Override
    public String toString() {
        return title + " (" + year + ") [" + String.join(", ", genres) + "]";
    }
}