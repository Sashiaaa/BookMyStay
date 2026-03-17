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

    @Override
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

    @Override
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

    @Override
    public String getRoomType()
    {
        return "Suite Room";
    }
}

import java.util.HashMap;
import java.util.Map;

class RoomInventory
{

    private Map<String, Integer> availabilityMap;

    public RoomInventory()
    {
        availabilityMap = new HashMap<>();

        availabilityMap.put("Single Room", 5);
        availabilityMap.put("Double Room", 3);
        availabilityMap.put("Suite Room", 2);
    }

    public int getAvailability(String roomType)
    {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public void updateAvailability(String roomType, int count)
    {
        availabilityMap.put(roomType, count);
    }

    public void bookRoom(String roomType)
    {
        int current = getAvailability(roomType);

        if (current > 0)
        {
            availabilityMap.put(roomType, current - 1);
            System.out.println(roomType + " booked successfully.");
        } else {
            System.out.println(roomType + " is not available.");
        }
    }

    public void displayInventory()
    {
        System.out.println("=== Room Inventory ===");

        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet())
        {
            System.out.println(entry.getKey() + " -> Available: " + entry.getValue());
        }
    }
}

public class main
{

    public static void main(String[] args)
    {

        // Create Room objects (Polymorphism)
        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        // Initialize Inventory
        RoomInventory inventory = new RoomInventory();

        // Display Room Details + Availability
        System.out.println("=== Hotel Rooms ===\n");

        single.displayDetails();
        System.out.println("Available: " + inventory.getAvailability(single.getRoomType()));
        System.out.println();

        doubleRoom.displayDetails();
        System.out.println("Available: " + inventory.getAvailability(doubleRoom.getRoomType()));
        System.out.println();

        suite.displayDetails();
        System.out.println("Available: " + inventory.getAvailability(suite.getRoomType()));
        System.out.println();

        // Perform booking
        System.out.println("=== Booking a Single Room ===");
        inventory.bookRoom("Single Room");
        System.out.println();

        // Show updated inventory
        inventory.displayInventory();

        System.out.println("\nApplication terminated.");
    }
}