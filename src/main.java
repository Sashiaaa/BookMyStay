import java.util.*;

class InvalidBookingException extends Exception
{
    public InvalidBookingException(String message)
    {
        super(message);
    }
}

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

    public void display()
    {
        System.out.println("Reservation ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Room ID: " + roomId);
    }

    public String getRoomType()
    {
        return roomType;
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


    public void validateRoomType(String roomType) throws InvalidBookingException
    {
        if (!availability.containsKey(roomType))
        {
            throw new InvalidBookingException("Invalid room type: " + roomType);
        }
    }

    public void validateAvailability(String roomType) throws InvalidBookingException
    {
        int available = availability.getOrDefault(roomType, 0);
        if (available <= 0)
        {
            throw new InvalidBookingException("No availability for room type: " + roomType);
        }
    }

    public void decrement(String roomType) throws InvalidBookingException
    {
        validateRoomType(roomType);
        validateAvailability(roomType);
        availability.put(roomType, availability.get(roomType) - 1);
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

    public BookingService(RoomInventory inventory)
    {
        this.inventory = inventory;
    }

    public void confirmBooking(String guestName, String roomType)
    {
        try
        {
            // Fail-fast validation
            inventory.validateRoomType(roomType);
            inventory.validateAvailability(roomType);

            // Generate IDs
            String roomId = generateRoomId(roomType);
            if (usedRoomIds.contains(roomId))
            {
                throw new InvalidBookingException("Duplicate Room ID generated!");
            }
            usedRoomIds.add(roomId);
            String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 5);

            // Update inventory
            inventory.decrement(roomType);

            // Create reservation and record history
            Reservation reservation = new Reservation(reservationId, guestName, roomType, roomId);
            history.add(reservation);

            System.out.println("Booking confirmed: " + reservationId);

        }
        catch (InvalidBookingException e)
        {
            // Graceful error handling
            System.out.println("Booking failed for " + guestName + ": " + e.getMessage());
        } catch (Exception e)
        {
            // Catch-all for unexpected errors
            System.out.println("Unexpected error for " + guestName + ": " + e.getMessage());
        }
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
            System.out.println("No bookings confirmed yet.");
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

        // Test bookings with valid and invalid inputs
        bookingService.confirmBooking("Alice", "Single Room");   // valid
        bookingService.confirmBooking("Bob", "Single Room");     // valid
        bookingService.confirmBooking("Charlie", "Single Room"); // fails, no availability
        bookingService.confirmBooking("David", "Triple Room");   // fails, invalid type

        // Display booking history
        bookingService.displayBookingHistory();

        // Display current inventory
        inventory.displayInventory();

        System.out.println("\nApplication terminated safely.");
    }
}