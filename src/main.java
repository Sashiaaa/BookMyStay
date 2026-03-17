abstract class Room
{

    private int beds;
    private double size; // in square meters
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

public class main
{

    public static void main(String[] args)
    {

        Room singleRoom = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suiteRoom = new SuiteRoom();

        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;

        System.out.println("=== Hotel Room Availability ===\n");

        singleRoom.displayDetails();
        System.out.println("Available: " + singleAvailable);
        System.out.println();

        doubleRoom.displayDetails();
        System.out.println("Available: " + doubleAvailable);
        System.out.println();

        suiteRoom.displayDetails();
        System.out.println("Available: " + suiteAvailable);
        System.out.println();

        System.out.println("Application terminated.");
    }
}