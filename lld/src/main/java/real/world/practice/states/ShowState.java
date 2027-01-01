package real.world.practice.states;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ShowState {
    public final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    public int availableSeats;
    public Set<String> bookings = new HashSet<>();

    public ShowState(int seats) {
        this.availableSeats = seats;
    }
}
