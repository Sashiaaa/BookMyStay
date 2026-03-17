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

    public String getReservationId() { return reservationId; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
    public String getGuestName() { return guestName; }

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

    public int getAvailability(String roomType)
    {
        return availability.getOrDefault(roomType, 0);
    }

    public void increment(String roomType)
    {
        availability.put(roomType, getAvailability(roomType) + 1);
    }

    public void decrement(String roomType)
    {
        availability.put(roomType, getAvailability(roomType) - 1);
    }

    public void displayInventory()
    {
        System.out.println("\n=== Inventory ===");
        for (Map.Entry<String, Integer> entry : availability.entrySet())
        {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}

class BookingService
{
    private RoomInventory inventory;
    private List<Reservation> history = new ArrayList<>();
    private Set<String> usedRoomIds = new HashSet<>();
    private Stack<String> rollbackStack = new Stack<>();

    public BookingService(RoomInventory inventory)
    {
        this.inventory = inventory;
    }

    public void confirmBooking(String guestName, String roomType)
    {
        int available = inventory.getAvailability(roomType);
        if (available <= 0)
        {
            System.out.println("Booking failed for " + guestName + ": No availability");
            return;
        }

        String roomId = generateRoomId(roomType);
        if (usedRoomIds.contains(roomId))
        {
            System.out.println("Booking failed for " + guestName + ": Duplicate room ID");
            return;
        }
        usedRoomIds.add(roomId);
        rollbackStack.push(roomId);
        inventory.decrement(roomType);
        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 5);
        Reservation reservation = new Reservation(reservationId, guestName, roomType, roomId);
        history.add(reservation);
        System.out.println("Booking confirmed: " + reservationId);
    }

    public void cancelBooking(String reservationId)
    {
        Reservation target = null;
        for (Reservation r : history)
        {
            if (r.getReservationId().equals(reservationId))
            {
                target = r;
                break;
            }
        }
        if (target == null)
        {
            System.out.println("Cancellation failed: Reservation not found");
            return;
        }
        String roomId = target.getRoomId();
        if (rollbackStack.isEmpty() || !rollbackStack.peek().equals(roomId))
        {
            System.out.println("Cancellation failed: Invalid rollback sequence for " + reservationId);
            return;
        }
        rollbackStack.pop();
        usedRoomIds.remove(roomId);
        inventory.increment(target.getRoomType());
        history.remove(target);
        System.out.println("Booking cancelled: " + reservationId);
    }

    private String generateRoomId(String roomType)
    {
        return roomType.substring(0, 2).toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 4);
    }

    public void displayBookingHistory()
    {
        System.out.println("\n=== Booking History ===");
        if (history.isEmpty())
        {
            System.out.println("No confirmed bookings");
            return;
        }
        for (Reservation r : history)
        {
            r.display();
        }
    }
}

public class main
{
    public static void main(String[] args)
    {
        RoomInventory inventory = new RoomInventory();
        BookingService bookingService = new BookingService(inventory);

        bookingService.confirmBooking("Alice", "Single Room");
        bookingService.confirmBooking("Bob", "Single Room");
        bookingService.confirmBooking("Charlie", "Single Room");
        bookingService.confirmBooking("David", "Double Room");

        bookingService.displayBookingHistory();
        inventory.displayInventory();

        bookingService.cancelBooking("RES-00001");
        bookingService.cancelBooking("RES-00002");

        bookingService.displayBookingHistory();
        inventory.displayInventory();

        System.out.println("\nApplication terminated safely.");
    }
}