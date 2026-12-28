
package real.world.practices;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import real.world.practice.TicketBookingService;

public class TicketBookingParallelTest {

    public static void main(String[] args) throws Exception {

        TicketBookingService service = new TicketBookingService();

        // Create two independent shows
        service.addShow("SHOW101", 1000);
        service.addShow("SHOW102", 1000);

        ExecutorService executor = Executors.newFixedThreadPool(20);

        List<Future<Boolean>> show101Futures = new ArrayList<>();
        List<Future<Boolean>> show102Futures = new ArrayList<>();

        long startTime = System.nanoTime();

        // Submit 1000 bookings for SHOW101
        for (int i = 1; i <= 1000; i++) {
            String customerId = "CUSTOMER_A_" + i;

            Future<Boolean> future = executor.submit(
                () -> service.bookTicket("SHOW101", customerId)
            );

            show101Futures.add(future);
        }

        // Submit 1000 bookings for SHOW102
        for (int i = 1; i <= 1000; i++) {
            String customerId = "CUSTOMER_B_" + i;

            Future<Boolean> future = executor.submit(
                () -> service.bookTicket("SHOW102", customerId)
            );

            show102Futures.add(future);
        }

        executor.shutdown();

        // Count successful bookings
        int show101Success = countSuccessfulBookings(show101Futures);
        int show102Success = countSuccessfulBookings(show102Futures);

        long endTime = System.nanoTime();

        System.out.println("SHOW101 successful bookings: " + show101Success);
        System.out.println("SHOW102 successful bookings: " + show102Success);

        System.out.println("SHOW101 available seats: "
                + service.availableSeats("SHOW101"));

        System.out.println("SHOW102 available seats: "
                + service.availableSeats("SHOW102"));

        System.out.println("Total successful bookings: "
                + (show101Success + show102Success));

        System.out.println("Execution time: "
                + ((endTime - startTime) / 1_000_000.0) + " ms");
    }

    private static int countSuccessfulBookings(
            List<Future<Boolean>> futures) throws Exception {

        int count = 0;

        for (Future<Boolean> future : futures) {
            if (future.get()) {
                count++;
            }
        }

        return count;
    }
}
