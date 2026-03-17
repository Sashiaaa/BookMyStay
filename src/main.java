import java.util.*;

class Reservation
{

    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType)
    {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName()
    {
        return guestName;
    }

    public String getRoomType()
    {
        return roomType;
    }
}

class BookingRequestQueue
{

    private Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation reservation)
    {
        queue.offer(reservation);
    }

    public Reservation getNextRequest()
    {
        return queue.poll(); // FIFO
    }

    public boolean isEmpty()
    {
        return queue.isEmpty();
    }
}

class RoomInventory
{

    private Map<String, Integer> availabilityMap = new HashMap<>();

    public RoomInventory()
    {
        availabilityMap.put("Single Room", 2);
        availabilityMap.put("Double Room", 1);
        availabilityMap.put("Suite Room", 1);
    }

    public int getAvailability(String roomType)
    {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public void decrement(String roomType)
    {
        availabilityMap.put(roomType, getAvailability(roomType) - 1);
    }

    public void displayInventory()
    {
        System.out.println("\n=== Inventory ===");
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet())
        {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}

class BookingService
{

    private RoomInventory inventory;

    private Map<String, Set<String>> allocatedRooms = new HashMap<>();

    private Set<String> allRoomIds = new HashSet<>();

    public BookingService(RoomInventory inventory)
    {
        this.inventory = inventory;
    }

    public void processBookings(BookingRequestQueue queue)
    {

        System.out.println("=== Processing Bookings ===\n");

        while (!queue.isEmpty())
        {

            Reservation request = queue.getNextRequest();

            String roomType = request.getRoomType();
            String guest = request.getGuestName();

            int available = inventory.getAvailability(roomType);

            if (available <= 0)
            {
                System.out.println("Booking failed for " + guest +
                        " (No " + roomType + " available)");
                continue;
            }

            String roomId = generateRoomId(roomType);

            if (allRoomIds.contains(roomId))
            {
                System.out.println("Error: Duplicate room ID detected!");
                continue;
            }

            allRoomIds.add(roomId);

            allocatedRooms
                    .computeIfAbsent(roomType, k -> new HashSet<>())
                    .add(roomId);

            inventory.decrement(roomType);

            System.out.println("Booking confirmed for " + guest +
                    " | Room Type: " + roomType +
                    " | Room ID: " + roomId);
        }
    }

    private String generateRoomId(String roomType)
    {
        return roomType.substring(0, 2).toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 5);
    }

    public void displayAllocations()
    {
        System.out.println("\n=== Allocated Rooms ===");

        for (Map.Entry<String, Set<String>> entry : allocatedRooms.entrySet())
        {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}

public class main
{

    public static void main(String[] args)
    {

        RoomInventory inventory = new RoomInventory();
        BookingRequestQueue queue = new BookingRequestQueue();
        BookingService bookingService = new BookingService(inventory);

        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Single Room"));
        queue.addRequest(new Reservation("Charlie", "Single Room")); // will fail
        queue.addRequest(new Reservation("David", "Double Room"));

        bookingService.processBookings(queue);

        bookingService.displayAllocations();
        inventory.displayInventory();

        System.out.println("\nApplication terminated.");
    }
}