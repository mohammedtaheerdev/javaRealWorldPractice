package real.world.practices;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import real.world.practice.TicketBookingService;

public class TicketBookingTest {

    public static void main(String[] args) throws Exception {

        TicketBookingService service = new TicketBookingService();

        service.addShow("SHOW101", 10);

        ExecutorService executor =
                Executors.newFixedThreadPool(20);

        List<Future<Boolean>> futures = new ArrayList<>();

        for (int i = 1; i <= 1000; i++) {

            String customerId = "CUSTOMER" + i;

            Future<Boolean> future = executor.submit(
                () -> service.bookTicket("SHOW101", customerId)
            );

            futures.add(future);
        }

        executor.shutdown();

        int successfulBookings = 0;

        for (Future<Boolean> future : futures) {
            if (future.get()) {
                successfulBookings++;
            }
        }

        System.out.println("Successful bookings: " + successfulBookings);
        System.out.println("Available seats: " + service.availableSeats("SHOW101"));
    }
}