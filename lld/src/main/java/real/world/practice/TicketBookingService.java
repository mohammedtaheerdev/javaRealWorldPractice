package real.world.practice;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import real.world.practice.states.ShowState;

public class TicketBookingService {

    private final Map<String, ShowState> shows = new ConcurrentHashMap<>();

    public TicketBookingService() {
        
    }

    public void addShow(String showId, int totalSeats) {
        if(totalSeats < 0) {
            return;
        }
        if(!isValidId(showId)) {
            return;
        }
        ShowState show = shows.computeIfAbsent(showId, id -> new ShowState(totalSeats));
    }

    public boolean bookTicket(String showId, String customerId) {
        if(!isValidId(showId)) {
            return false;
        }

        ShowState show = shows.get(showId);
        if (show == null) {
            return false;
        }
        synchronized (show) {
            if(show.availableSeats <= 0) {
                return false;
            }
            if(!isValidId(customerId)) {
                return false;
            }
            if(show.bookings.contains(customerId)) {
                return false;
            }
            show.availableSeats--;
            show.bookings.add(customerId);
            return true;
        }
    }

    public boolean cancelTicket(String showId, String customerId) {
        if(!isValidId(showId) || !isValidId(customerId)) {
            return false;
        }

        ShowState show = shows.get(showId);
        if (show == null) {
            return false;
        }
        synchronized (show) {
            if(!show.bookings.contains(customerId)) {
                return false;
            }
            show.availableSeats++;
            show.bookings.remove(customerId);
            return true;
        }
    }

    public int availableSeats(String showId) {
        if(!isValidId(showId)) {
            return 0;
        }

        ShowState show = shows.get(showId);
        if (show == null) {
            return 0;
        }
        synchronized (show) {
            return show.availableSeats;
        }
    }

    private boolean isValidId(String id) {
        return id != null && !id.isBlank();
    }
}