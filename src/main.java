import java.util.*;

class AddOnService
{

    private String name;
    private double price;

    public AddOnService(String name, double price)
    {
        this.name = name;
        this.price = price;
    }

    public String getName()
    {
        return name;
    }

    public double getPrice()
    {
        return price;
    }

    public void display()
    {
        System.out.println(name + " ($" + price + ")");
    }
}

class AddOnServiceManager
{

    private Map<String, List<AddOnService>> reservationServices = new HashMap<>();

    public void addService(String reservationId, AddOnService service)
    {

        reservationServices
                .computeIfAbsent(reservationId, k -> new ArrayList<>())
                .add(service);

        System.out.println("Added service: " + service.getName() +
                " to Reservation: " + reservationId);
    }

    public List<AddOnService> getServices(String reservationId)
    {
        return reservationServices.getOrDefault(reservationId, new ArrayList<>());
    }

    public double calculateTotalCost(String reservationId)
    {

        double total = 0.0;

        for (AddOnService service : getServices(reservationId))
        {
            total += service.getPrice();
        }

        return total;
    }

    public void displayServices(String reservationId)
    {

        List<AddOnService> services = getServices(reservationId);

        System.out.println("\n=== Add-On Services for Reservation: " + reservationId + " ===");

        if (services.isEmpty())
        {
            System.out.println("No add-on services selected.");
            return;
        }

        for (AddOnService service : services)
        {
            service.display();
        }

        System.out.println("Total Add-On Cost: $" + calculateTotalCost(reservationId));
    }
}

public class main
{

    public static void main(String[] args)
    {

        String reservation1 = "RES-101";
        String reservation2 = "RES-102";

        AddOnServiceManager serviceManager = new AddOnServiceManager();

        AddOnService breakfast = new AddOnService("Breakfast", 10.0);
        AddOnService wifi = new AddOnService("WiFi", 5.0);
        AddOnService spa = new AddOnService("Spa Access", 25.0);

        serviceManager.addService(reservation1, breakfast);
        serviceManager.addService(reservation1, wifi);

        serviceManager.addService(reservation2, spa);
        serviceManager.addService(reservation2, breakfast);

        serviceManager.displayServices(reservation1);
        serviceManager.displayServices(reservation2);

        System.out.println("\nApplication terminated.");
    }
}