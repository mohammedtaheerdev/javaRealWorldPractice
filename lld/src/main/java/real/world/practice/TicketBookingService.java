package real.world.practice;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class TicketBookingService {

    private Map<String, Integer> shows = new HashMap<>();

    private Map<String, Set<String>> bookings = new HashMap<>();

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
        shows.computeIfAbsent(showId, id -> totalSeats);
        bookings.computeIfAbsent(showId, id -> new HashSet<>());
    }

    public boolean bookTicket(String showId, String customerId) {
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

    public boolean cancelTicket(String showId, String customerId) {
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

    public int availableSeats(String showId) {
        if(!shows.containsKey(showId)) {
            return 0;
        }
        return shows.get(showId);
    }

    private boolean isValidId(String id) {
        return id != null && !id.isBlank();
    }
}