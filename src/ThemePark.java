import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Registers attractions by ID and combines their attendance reports. */
public final class ThemePark {
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();
    private final SeatTally concurrentSeats = new SeatTally();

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

    /**
     * Runs one task per attraction and waits for every task. The run owns cycle
     * scheduling for the registered attractions until it returns.
     */
    public synchronized long runConcurrently(int cyclesPerAttraction)
            throws InterruptedException, ExecutionException {
        if (cyclesPerAttraction <= 0) {
            throw new IllegalArgumentException("Cycles per attraction must be positive.");
        }

        List<Attraction> scheduled = getAttractions();
        concurrentSeats.reset(getTotalSeatCount());
        if (scheduled.isEmpty()) {
            System.out.println("Park: no attractions to schedule.");
            return 0;
        }

        ExecutorService pool = Executors.newFixedThreadPool(Math.min(4, scheduled.size()));
        try {
            List<Future<?>> tasks = new ArrayList<>();
            for (Attraction attraction : scheduled) {
                tasks.add(pool.submit(() -> runCycles(attraction, cyclesPerAttraction)));
            }
            for (Future<?> task : tasks) {
                task.get();
            }
            System.out.println("Park: all attraction tasks finished.");
            return getConcurrentSeatTotal();
        } finally {
            stopWorkers(pool);
        }
    }

    private static void stopWorkers(ExecutorService pool) {
        pool.shutdownNow();
        boolean interrupted = false;
        // Keep the registry locked until workers stop, so a retry cannot reset a live tally.
        while (!pool.isTerminated()) {
            try {
                pool.awaitTermination(1, TimeUnit.DAYS);
            } catch (InterruptedException error) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /** Returns the running seat total during or after the latest concurrent run. */
    public long getConcurrentSeatTotal() {
        return concurrentSeats.get();
    }

    private void runCycles(Attraction attraction, int cycles) {
        String task = Thread.currentThread().getName() + " " + attraction.getId();
        System.out.println(task + ": started.");
        for (int cycle = 0; cycle < cycles && !Thread.currentThread().isInterrupted(); cycle++) {
            int seats = attraction.runCycle();
            concurrentSeats.add(seats);
        }
        System.out.println(task + ": finished.");
    }

    /** A separate lock serializes updates without locking the park or another attraction. */
    private static final class SeatTally {
        private long seats;

        synchronized void reset(long start) {
            seats = start;
        }

        synchronized void add(int additionalSeats) {
            seats += additionalSeats;
        }

        synchronized long get() {
            return seats;
        }
    }
}
