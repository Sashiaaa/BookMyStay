import java.util.*;
import java.util.concurrent.*;
class Reservation
{
    private String reservationId;
    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String reservationId, String guestName, String roomType, String roomId)
    {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
    }

    public String getRoomType() { return roomType; }
    public String getReservationId() { return reservationId; }
    public void display()
    {
        System.out.println("Reservation ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Room ID: " + roomId);
    }
}

class RoomInventory
{
    private Map<String, Integer> availability = new HashMap<>();

    public RoomInventory()
    {
        availability.put("Single Room", 2);
        availability.put("Double Room", 1);
    }

    public synchronized boolean allocateRoom(String roomType)
    {
        int available = availability.getOrDefault(roomType, 0);
        if (available <= 0) return false;
        availability.put(roomType, available - 1);
        return true;
    }

    public synchronized void increment(String roomType)
    {
        availability.put(roomType, availability.getOrDefault(roomType, 0) + 1);
    }

    public synchronized void displayInventory()
    {
        System.out.println("\n=== Inventory ===");
        for (Map.Entry<String, Integer> e : availability.entrySet())
        {
            System.out.println(e.getKey() + " -> " + e.getValue());
        }
    }
}

class BookingService
{
    private RoomInventory inventory;
    private List<Reservation> history = Collections.synchronizedList(new ArrayList<>());
    private Queue<String[]> bookingQueue = new LinkedList<>();

    public BookingService(RoomInventory inventory)
    {
        this.inventory = inventory;
    }

    public void submitBooking(String guestName, String roomType)
    {
        synchronized (bookingQueue)
        {
            bookingQueue.offer(new String[]{guestName, roomType});
        }
    }

    public void processBookings()
    {
        while (true)
        {
            String[] request;
            synchronized (bookingQueue)
            {
                request = bookingQueue.poll();
            }
            if (request == null) break;
            processSingleBooking(request[0], request[1]);
        }
    }

    private void processSingleBooking(String guestName, String roomType)
    {
        boolean allocated = inventory.allocateRoom(roomType);
        if (!allocated)
        {
            System.out.println("Booking failed for " + guestName + " (" + roomType + ")");
            return;
        }
        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 5);
        String roomId = roomType.substring(0, 2).toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 4);
        Reservation reservation = new Reservation(reservationId, guestName, roomType, roomId);
        history.add(reservation);
        System.out.println("Booking confirmed: " + reservationId + " for " + guestName);
    }

    public void displayHistory()
    {
        System.out.println("\n=== Booking History ===");
        synchronized (history)
        {
            for (Reservation r : history) r.display();
        }
    }
}

public class main
{
    public static void main(String[] args) throws InterruptedException
    {
        RoomInventory inventory = new RoomInventory();
        BookingService bookingService = new BookingService(inventory);

        String[][] requests = {
                {"Alice", "Single Room"},
                {"Bob", "Single Room"},
                {"Charlie", "Single Room"},
                {"David", "Double Room"},
                {"Eve", "Double Room"}
        };

        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (String[] req : requests)
        {
            executor.submit(() -> bookingService.submitBooking(req[0], req[1]));
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // Process bookings concurrently in multiple threads
        ExecutorService processor = Executors.newFixedThreadPool(2);
        for (int i = 0; i < 2; i++)
        {
            processor.submit(bookingService::processBookings);
        }
        processor.shutdown();
        processor.awaitTermination(5, TimeUnit.SECONDS);

        bookingService.displayHistory();
        inventory.displayInventory();

        System.out.println("\nApplication terminated safely under concurrency.");
    }
}