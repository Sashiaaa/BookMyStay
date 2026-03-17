import java.util.*;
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

    public String getReservationId()
    {
        return reservationId;
    }

    public String getGuestName()
    {
        return guestName;
    }

    public String getRoomType()
    {
        return roomType;
    }

    public String getRoomId()
    {
        return roomId;
    }

    public void display()
    {
        System.out.println("Reservation ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Room ID: " + roomId);
    }
}

class BookingHistory
{

    private List<Reservation> history = new ArrayList<>();

    public void addReservation(Reservation reservation)
    {
        history.add(reservation);
    }

    public List<Reservation> getAllReservations()
    {
        return new ArrayList<>(history); // defensive copy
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

    public int getAvailability(String roomType)
    {
        return availability.getOrDefault(roomType, 0);
    }

    public void decrement(String roomType)
    {
        availability.put(roomType, getAvailability(roomType) - 1);
    }
}

class BookingService
{

    private RoomInventory inventory;
    private BookingHistory history;

    private Set<String> usedRoomIds = new HashSet<>();

    public BookingService(RoomInventory inventory, BookingHistory history)
    {
        this.inventory = inventory;
        this.history = history;
    }

    public void confirmBooking(String guestName, String roomType)
    {

        if (inventory.getAvailability(roomType) <= 0)
        {
            System.out.println("Booking failed for " + guestName);
            return;
        }

        String roomId = generateRoomId(roomType);
        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 5);

        if (usedRoomIds.contains(roomId))
        {
            System.out.println("Duplicate Room ID detected!");
            return;
        }

        usedRoomIds.add(roomId);

        inventory.decrement(roomType);

        Reservation reservation = new Reservation(
                reservationId, guestName, roomType, roomId
        );

        history.addReservation(reservation);

        System.out.println("Booking confirmed: " + reservationId);
    }

    private String generateRoomId(String roomType)
    {
        return roomType.substring(0, 2).toUpperCase() + "-" +
                UUID.randomUUID().toString().substring(0, 4);
    }
}

class BookingReportService
{

    private BookingHistory history;

    public BookingReportService(BookingHistory history)
    {
        this.history = history;
    }

    public void displayAllBookings()
    {

        System.out.println("\n=== Booking History ===");

        List<Reservation> reservations = history.getAllReservations();

        if (reservations.isEmpty())
        {
            System.out.println("No bookings found.");
            return;
        }

        for (Reservation r : reservations)
        {
            r.display();
        }
    }

    public void generateSummaryReport()
    {

        System.out.println("\n=== Booking Summary Report ===");

        Map<String, Integer> countByType = new HashMap<>();

        for (Reservation r : history.getAllReservations())
        {
            countByType.put(
                    r.getRoomType(),
                    countByType.getOrDefault(r.getRoomType(), 0) + 1
            );
        }

        for (Map.Entry<String, Integer> entry : countByType.entrySet())
        {
            System.out.println(entry.getKey() + " Bookings: " + entry.getValue());
        }
    }
}

public class main
{

    public static void main(String[] args)
    {

        // Initialize core components
        RoomInventory inventory = new RoomInventory();
        BookingHistory history = new BookingHistory();
        BookingService bookingService = new BookingService(inventory, history);
        BookingReportService reportService = new BookingReportService(history);

        // Confirm bookings
        bookingService.confirmBooking("Alice", "Single Room");
        bookingService.confirmBooking("Bob", "Single Room");
        bookingService.confirmBooking("Charlie", "Single Room"); // will fail
        bookingService.confirmBooking("David", "Double Room");

        // Admin views history
        reportService.displayAllBookings();

        // Admin generates report
        reportService.generateSummaryReport();

        System.out.println("\nApplication terminated.");
    }
}