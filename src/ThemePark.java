import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Registers attractions by ID and combines their attendance reports. */
public final class ThemePark {
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();

    /** Registers a new ID and keeps the existing attraction if the ID is taken. */
    public synchronized boolean register(Attraction attraction) {
        Objects.requireNonNull(attraction, "Attraction");
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("Park: duplicate attraction ID " + attraction.getId() + " rejected.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("Park: registered " + attraction);
        return true;
    }

    /** Looks up an attraction directly using its case-sensitive ID. */
    public synchronized Attraction findAttraction(String id) {
        Attraction attraction = attractions.get(id);
        String result = attraction == null ? "missing" : attraction.getName();
        System.out.println("Park: lookup " + id + " -> " + result);
        return attraction;
    }

    /** Returns a snapshot of the registry in registration order. */
    public synchronized List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /** Counts each visitor ID once, even when it occurs in several histories. */
    public int getDistinctVisitorCount() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : getAttractions()) {
            distinct.addAll(attraction.getVisitHistory());
        }
        return distinct.size();
    }

    /** Counts all seats occupied, including repeat visits. */
    public long getTotalSeatCount() {
        long total = 0;
        for (Attraction attraction : getAttractions()) {
            total += attraction.getSeatCount();
        }
        return total;
    }

    /** Prints occupancy for each attraction and the park-wide distinct visitor count. */
    public void reportAttendance() {
        for (Attraction attraction : getAttractions()) {
            System.out.println("Park: " + attraction.getId() + " " + attraction.getName()
                    + " served " + attraction.getSeatCount() + " seat(s).");
        }
        System.out.println("Park: total seats = " + getTotalSeatCount()
                + ", distinct visitors = " + getDistinctVisitorCount());
    }
}
