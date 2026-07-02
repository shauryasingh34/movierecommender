import java.util.HashMap;
import java.util.Map;

/**
 * Represents a user of the recommendation system.
 * Stores ratings the user has given to movies (movieId -> rating 1-5).
 */
public class User {

    private final String name;
    private final Map<Integer, Double> ratings; // movieId -> rating (1.0 - 5.0)

    public User(String name) {
        this.name = name;
        this.ratings = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void rate(int movieId, double rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        ratings.put(movieId, rating);
    }

    public void removeRating(int movieId) {
        ratings.remove(movieId);
    }

    public boolean hasRated(int movieId) {
        return ratings.containsKey(movieId);
    }

    public Double getRating(int movieId) {
        return ratings.get(movieId);
    }

    public Map<Integer, Double> getRatings() {
        return ratings;
    }

    public double getAverageRating() {
        if (ratings.isEmpty()) return 0;
        double sum = 0;
        for (double r : ratings.values()) sum += r;
        return sum / ratings.size();
    }

    @Override
    public String toString() {
        return name;
    }
}