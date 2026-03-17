import java.util.*;
abstract class Room
{

    private int beds;
    private double size;
    private double price;

    public Room(int beds, double size, double price)
    {
        this.beds = beds;
        this.size = size;
        this.price = price;
    }

    public int getBeds()
    {
        return beds;
    }

    public double getSize()
    {
        return size;
    }

    public double getPrice()
    {
        return price;
    }

    public abstract String getRoomType();

    public void displayDetails()
    {
        System.out.println("Room Type: " + getRoomType());
        System.out.println("Beds: " + beds);
        System.out.println("Size: " + size + " sqm");
        System.out.println("Price: $" + price);
    }
}

class SingleRoom extends Room
{
    public SingleRoom()
    {
        super(1, 20.0, 50.0);
    }

    public String getRoomType()
    {
        return "Single Room";
    }
}

class DoubleRoom extends Room
{
    public DoubleRoom()
    {
        super(2, 35.0, 90.0);
    }

    public String getRoomType()
    {
        return "Double Room";
    }
}

class SuiteRoom extends Room
{
    public SuiteRoom()
    {
        super(3, 60.0, 150.0);
    }

    public String getRoomType()
    {
        return "Suite Room";
    }
}

class RoomInventory
{

    private Map<String, Integer> availabilityMap;

    public RoomInventory()
    {
        availabilityMap = new HashMap<>();

        availabilityMap.put("Single Room", 5);
        availabilityMap.put("Double Room", 3);
        availabilityMap.put("Suite Room", 0); // intentionally unavailable
    }

    // Read-only access
    public int getAvailability(String roomType)
    {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public void bookRoom(String roomType)
    {
        int current = getAvailability(roomType);

        if (current > 0)
        {
            availabilityMap.put(roomType, current - 1);
            System.out.println(roomType + " booked successfully.");
        }
        else
        {
            System.out.println(roomType + " is not available.");
        }
    }
}

class RoomSearchService
{

    private RoomInventory inventory;
    private List<Room> rooms;

    public RoomSearchService(RoomInventory inventory, List<Room> rooms)
    {
        this.inventory = inventory;
        this.rooms = rooms;
    }

    public void searchAvailableRooms()
    {

        System.out.println("=== Available Rooms ===\n");

        boolean found = false;

        for (Room room : rooms)
        {

            int available = inventory.getAvailability(room.getRoomType());

            if (available > 0)
            {
                room.displayDetails();
                System.out.println("Available: " + available);
                System.out.println();
                found = true;
            }
        }

        if (!found)
        {
            System.out.println("No rooms available at the moment.");
        }
    }
}

public class main
{

    public static void main(String[] args)
    {

        RoomInventory inventory = new RoomInventory();

        List<Room> rooms = new ArrayList<>();
        rooms.add(new SingleRoom());
        rooms.add(new DoubleRoom());
        rooms.add(new SuiteRoom());

        RoomSearchService searchService = new RoomSearchService(inventory, rooms);

        searchService.searchAvailableRooms();

        System.out.println("\nApplication terminated.");
    }
}