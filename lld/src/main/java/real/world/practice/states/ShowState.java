package real.world.practice.states;

import java.util.HashSet;
import java.util.Set;

public class ShowState {
    public int availableSeats;
    public Set<String> bookings = new HashSet<>();

    public ShowState(int seats) {
        this.availableSeats = seats;
    }

}
