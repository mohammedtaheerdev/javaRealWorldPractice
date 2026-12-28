package real.world.practice;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TicketBookingService {

    private Map<String, Integer> shows = new ConcurrentHashMap<>();

    private Map<String, Object> showLocks = new ConcurrentHashMap<>();

    private Map<String, Set<String>> bookings = new ConcurrentHashMap<>();

    public TicketBookingService() {
        // TODO
    }

    public void addShow(String showId, int totalSeats) {
        if(totalSeats < 0) {
            return;
        }
        if(!isValidId(showId)) {
            return;
        }
        Object lock = showLocks.computeIfAbsent(showId, id -> new Object());
        synchronized (lock) {
            shows.computeIfAbsent(showId, id -> totalSeats);
            bookings.computeIfAbsent(showId, id -> new HashSet<>());
        }
    }

    public boolean bookTicket(String showId, String customerId) {
        Object sLock = showLocks.get(showId);
        if (sLock == null) {
            return false;
        }
        synchronized (sLock) {
            if(!shows.containsKey(showId) || shows.get(showId) <= 0) {
                return false;
            }
            if(!isValidId(customerId)) {
                return false;
            }
            if(bookings.get(showId).contains(customerId)) {
                return false;
            }
            shows.put(showId, shows.get(showId) - 1);
            bookings.get(showId).add(customerId);
            return true;
        }
    }

    public boolean cancelTicket(String showId, String customerId) {
        Object sLock = showLocks.get(showId);
        if (sLock == null) {
            return false;
        }
        synchronized (sLock) {
            if(!shows.containsKey(showId)) {
                return false;
            }
            if(!bookings.get(showId).contains(customerId)) {
                return false;
            }
            shows.put(showId, shows.get(showId) + 1);
            bookings.get(showId).remove(customerId);
            return true;
        }
    }

    public int availableSeats(String showId) {
        Object sLock = showLocks.get(showId);
        if (sLock == null) {
            return 0;
        }
        synchronized (sLock) {
            if(!shows.containsKey(showId)) {
                return 0;
            }
            return shows.get(showId);
        }
    }

    private boolean isValidId(String id) {
        return id != null && !id.isBlank();
    }
}