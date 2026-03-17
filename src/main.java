import java.io.*;
import java.util.*;

class Reservation implements Serializable
{
    private static final long serialVersionUID = 1L;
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
    public String getGuestName() { return guestName; }
    public String getRoomId() { return roomId; }

    public void display()
    {
        System.out.println("Reservation ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Room ID: " + roomId);
    }
}

class RoomInventory implements Serializable
{
    private static final long serialVersionUID = 1L;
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
        for (Map.Entry<String, Integer> e : availability.entrySet())
        {
            System.out.println(e.getKey() + " -> " + e.getValue());
        }
    }
}

class BookingService implements Serializable
{
    private static final long serialVersionUID = 1L;
    private RoomInventory inventory;
    private List<Reservation> history = new ArrayList<>();
    private Set<String> usedRoomIds = new HashSet<>();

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

        String roomId = roomType.substring(0, 2).toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 4);
        if (usedRoomIds.contains(roomId))
        {
            System.out.println("Booking failed for " + guestName + ": Duplicate room ID");
            return;
        }
        usedRoomIds.add(roomId);
        inventory.decrement(roomType);

        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 5);
        Reservation reservation = new Reservation(reservationId, guestName, roomType, roomId);
        history.add(reservation);
        System.out.println("Booking confirmed: " + reservationId + " for " + guestName);
    }

    public void displayBookingHistory()
    {
        System.out.println("\n=== Booking History ===");
        if (history.isEmpty())
        {
            System.out.println("No confirmed bookings");
            return;
        }
        for (Reservation r : history) r.display();
    }

    public List<Reservation> getHistory() { return history; }
    public RoomInventory getInventory() { return inventory; }

    public void setHistory(List<Reservation> history) { this.history = history; }
    public void setInventory(RoomInventory inventory) { this.inventory = inventory; }
}

class PersistenceService
{
    private static final String FILE_PATH = "hotel_state.dat";

    public static void saveState(BookingService bookingService)
    {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_PATH)))
        {
            out.writeObject(bookingService.getInventory());
            out.writeObject(bookingService.getHistory());
            System.out.println("\nState saved successfully.");
        }
        catch (IOException e)
        {
            System.out.println("Failed to save state: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static void restoreState(BookingService bookingService)
    {
        File file = new File(FILE_PATH);
        if (!file.exists())
        {
            System.out.println("No previous state found, starting fresh.");
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_PATH)))
        {
            RoomInventory inventory = (RoomInventory) in.readObject();
            List<Reservation> history = (List<Reservation>) in.readObject();
            bookingService.setInventory(inventory);
            bookingService.setHistory(history);
            System.out.println("State restored successfully.");
        }
        catch (IOException | ClassNotFoundException e)
        {
            System.out.println("Failed to restore state: " + e.getMessage());
        }
    }
}

public class main
{
    public static void main(String[] args)
    {
        RoomInventory inventory = new RoomInventory();
        BookingService bookingService = new BookingService(inventory);

        PersistenceService.restoreState(bookingService);

        bookingService.confirmBooking("Alice", "Single Room");
        bookingService.confirmBooking("Bob", "Single Room");
        bookingService.confirmBooking("Charlie", "Double Room");

        bookingService.displayBookingHistory();
        bookingService.getInventory().displayInventory();

        PersistenceService.saveState(bookingService);

        System.out.println("\nApplication terminated safely with persistence.");
    }
}