
package real.world.practices;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import real.world.practice.TicketBookingService;

public class TicketBookingParallelTest {

    public static void main(String[] args) throws Exception {

        TicketBookingService service = new TicketBookingService();

        service.addShow("SHOW101", 1000);
        service.addShow("SHOW102", 1000);

        int totalCustomers = 1000;

        ExecutorService executor = Executors.newFixedThreadPool(20);

        // Counts how many workers are ready to start
        CountDownLatch readyLatch = new CountDownLatch(20);

        // Keeps workers waiting until the main thread releases them
        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<Boolean>> show101Futures = new ArrayList<>();
        List<Future<Boolean>> show102Futures = new ArrayList<>();

        for (int i = 1; i <= totalCustomers; i++) {

            String customerId = "CUSTOMER_A_" + i;

            Future<Boolean> future = executor.submit(() -> {

                readyLatch.countDown();

                startLatch.await();

                return service.bookTicket("SHOW101", customerId);
            });

            show101Futures.add(future);
        }

        for (int i = 1; i <= totalCustomers; i++) {

            String customerId = "CUSTOMER_B_" + i;

            Future<Boolean> future = executor.submit(() -> {

                readyLatch.countDown();

                startLatch.await();

                return service.bookTicket("SHOW102", customerId);
            });

            show102Futures.add(future);
        }

        // Wait until all workers are ready
        readyLatch.await();

        long startTime = System.nanoTime();

        // Release all workers
        startLatch.countDown();

        int show101Success = countSuccessfulBookings(show101Futures);
        int show102Success = countSuccessfulBookings(show102Futures);

        long endTime = System.nanoTime();

        executor.shutdown();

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
